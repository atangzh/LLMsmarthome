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

  const addDevice = (device: Device) => {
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
