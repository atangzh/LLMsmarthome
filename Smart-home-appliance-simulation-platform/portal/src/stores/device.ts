import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Device } from '@/types/device'

const STORAGE_KEY = 'smart_home_devices'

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

  // 自动计算设备位置（网格布局）
  const calculateAutoPosition = () => {
    const GRID_COLS = 5  // 每行5个设备
    const GRID_SPACING_X = 140  // 水平间距（减小）
    const GRID_SPACING_Y = 180  // 垂直间距（减小）
    const START_X = 30  // 起始X位置
    const START_Y = 50  // 起始Y位置

    const index = devices.value.length
    const row = Math.floor(index / GRID_COLS)
    const col = index % GRID_COLS

    return {
      x: START_X + col * GRID_SPACING_X,
      y: START_Y + row * GRID_SPACING_Y
    }
  }

  const addDevice = (device: Device) => {
    // 如果没有位置或位置为默认值，自动计算位置
    if (!device.position || 
        (device.position.x === 0 && device.position.y === 0) ||
        (device.position.x === 50 && device.position.y === 50)) {
      device.position = calculateAutoPosition()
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
      const newDevice: Device = {
        id: deviceId,
        userId: updates.userId || 0,
        name: updates.name || '未知设备',
        type: updates.type || 'air_conditioner',
        status: updates.status || 'off',
        position: updates.position || { x: 0, y: 0 },
        properties: updates.properties || {},
        isRunning: updates.isRunning || false,
        createdAt: updates.createdAt || new Date().toISOString()
      }
      devices.value.push(newDevice)
      saveToStorage()
      console.log('✅ New device created:', deviceId, 'name:', newDevice.name, 'type:', newDevice.type)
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
