import { defineStore } from 'pinia'
import { ref } from 'vue'
import mqtt, { MqttClient } from 'mqtt'
import { useDeviceStore } from './device'
import type { Device } from '@/types/device'

export const useMqttStore = defineStore('mqtt', () => {
  const client = ref<MqttClient | null>(null)
  const isConnected = ref(false)
  const brokerUrl = ref('ws://localhost:8083/mqtt')

  const connect = () => {
    client.value = mqtt.connect(brokerUrl.value, {
      username: 'atang',
      password: '123456'
    })

    client.value.on('connect', () => {
      isConnected.value = true
      console.log('MQTT 连接成功')

      // 订阅所有设备状态主题
      subscribe('smart/home/status/#')
      // 订阅控制主题以接收控制平台的命令
      subscribe('smart/home/control/#')
      // 订阅设备创建主题以接收控制平台创建设备的消息（包含位置信息）
      subscribe('smart/home/device/create')
    })

    client.value.on('disconnect', () => {
      isConnected.value = false
      console.log('MQTT 断开连接')
    })

    client.value.on('error', (error: Error) => {
      console.error('MQTT 连接错误:', error)
    })

    // 监听消息并更新设备状态
    client.value.on('message', (topic: string, message: Buffer) => {
      console.log('📥 Received MQTT message:', topic, message.toString())
      
      if (topic.startsWith('smart/home/status/')) {
        try {
          const deviceId = topic.split('/').pop()
          const statusData = JSON.parse(message.toString())
          console.log('📊 Parsed status data:', deviceId, statusData)

          // 更新设备状态
          const deviceStore = useDeviceStore()

          // 提取状态和属性
          const updates: any = {
            status: statusData.status,
            isRunning: statusData.status === 'on'
          }

          // 提取设备基本信息
          if (statusData.name) {
            updates.name = statusData.name
          }
          if (statusData.type) {
            updates.type = statusData.type
          }
          if (statusData.position) {
            updates.position = statusData.position
          }

          // 更新 properties 中的具体属性（只保留设备属性，不包含基本信息）
          const properties: any = {}
          if (statusData.brightness !== undefined) {
            properties.brightness = statusData.brightness
          }
          if (statusData.temp !== undefined) {
            properties.temp = statusData.temp
          }
          if (statusData.level !== undefined) {
            properties.level = statusData.level
          }
          if (statusData.colorTemp !== undefined) {
            properties.colorTemp = statusData.colorTemp
          }
          if (statusData.mode !== undefined) {
            properties.mode = statusData.mode
          }
          if (statusData.openPercent !== undefined) {
            properties.openPercent = statusData.openPercent
            // 根据openPercent的值更新status
            if (statusData.openPercent === 0) {
              updates.status = 'off'
              updates.isRunning = false
            } else if (statusData.openPercent > 0) {
              updates.status = 'on'
              updates.isRunning = true
            }
          }
          if (statusData.speed !== undefined) {
            properties.speed = statusData.speed
          }
          
          // 如果有其他属性，也添加进去
          if (Object.keys(properties).length > 0) {
            updates.properties = properties
          }

          deviceStore.updateDevice(deviceId!, updates)
          console.log('✅ Device updated:', deviceId, 'status:', statusData.status, 'isRunning:', updates.isRunning)
        } catch (error) {
          console.error('解析MQTT消息失败:', error)
        }
      } else if (topic.startsWith('smart/home/control/')) {
        try {
          const deviceId = topic.split('/').pop()
          const commandData = JSON.parse(message.toString())
          console.log('🎮 Received control command for device:', deviceId, commandData)

          // 过滤掉心跳消息
          if (deviceId === 'heartbeat') {
            console.log('⏭ 忽略心跳消息')
            return
          }

          // 处理控制命令
          const deviceStore = useDeviceStore()
          const device = deviceStore.getDevice(deviceId!)

          if (device) {
            const cmd = commandData.cmd
            const params = commandData.params || {}

            // 根据命令类型更新设备状态
            const updates: any = {}

            // 支持多种命令格式
            if (cmd === 'toggle' || cmd === 'on' || cmd === 'off' || cmd === 'turn_on' || cmd === 'turn_off') {
              updates.status = (cmd === 'off' || cmd === 'turn_off') ? 'off' : 'on'
              updates.isRunning = !(cmd === 'off' || cmd === 'turn_off')
            } else if (cmd === 'set_property' && params) {
              // 更新设备属性
              updates.properties = { ...device.properties, ...params }
            }

            // 应用更新
            if (Object.keys(updates).length > 0) {
              deviceStore.updateDevice(deviceId!, updates)
              console.log('✅ Device control applied:', deviceId, updates)

              // 发布设备状态更新
              publishDeviceStatus(deviceId!, device, updates)
            }
          }
        } catch (error) {
          console.error('处理控制命令失败:', error)
        }
      } else if (topic === 'smart/home/device/create') {
        // 处理控制平台发送的设备创建消息
        try {
          const createData = JSON.parse(message.toString())
          console.log('🏗️ Received device create message:', createData)

          const deviceStore = useDeviceStore()
          const deviceId = createData.deviceId
          const deviceType = createData.deviceType
          const deviceName = createData.deviceName
          const position = createData.position

          // 检查设备是否已存在
          const existingDevice = deviceStore.getDevice(deviceId)
          if (existingDevice) {
            console.log('Device already exists:', deviceId)
            // 如果提供了位置信息，更新位置
            if (position && position.x !== undefined && position.y !== undefined) {
              deviceStore.updateDevice(deviceId, { position })
              console.log('Updated device position:', deviceId, position)
            }
            // 如果控制平台要求更新状态（通过autoStart字段）
            if (createData.autoStart === true) {
              deviceStore.updateDevice(deviceId, { 
                status: 'on',
                isRunning: true 
              })
              console.log('Updated device status to ON:', deviceId)
            }
            return
          }

          // 创建设备时根据autoStart设置初始状态
          const initialStatus = createData.autoStart === true ? 'on' : 'off'
          const initialIsRunning = createData.autoStart === true

          // 创建新设备 - 不设置默认位置，让addDevice自动计算
          const newDevice: Device = {
            id: deviceId,
            name: deviceName || '未知设备',
            type: deviceType as Device['type'],
            status: initialStatus,
            isRunning: initialIsRunning,
            position: position,
            properties: {},
            createdAt: new Date().toISOString(),
            userId: 1
          }

          deviceStore.addDevice(newDevice)
          console.log('✅ Device created from MQTT:', deviceId, 'position:', newDevice.position, 'status:', initialStatus)
        } catch (error) {
          console.error('处理设备创建消息失败:', error)
        }
      }
    })
  }

  const disconnect = () => {
    if (client.value) {
      client.value.end()
      isConnected.value = false
    }
  }

  const subscribe = (topic: string) => {
    if (client.value && isConnected.value) {
      client.value.subscribe(topic)
    }
  }

  const publish = (topic: string, message: string) => {
    console.log('📤 publish called - client:', !!client.value, 'isConnected:', isConnected.value)
    if (client.value && isConnected.value) {
      console.log('📤 Publishing MQTT message:', topic, message)
      try {
        client.value.publish(topic, message, { qos: 1 }, (err) => {
          if (err) {
            console.error('❌ MQTT publish error:', err)
          } else {
            console.log('✅ MQTT message published successfully')
          }
        })
      } catch (error) {
        console.error('❌ MQTT publish exception:', error)
      }
    } else {
      console.error('❌ Cannot publish MQTT message - client or connection not ready')
      console.error('  client.value:', client.value)
      console.error('  isConnected.value:', isConnected.value)
    }
  }

  const publishDeviceStatus = (deviceId: string, device: any, updates: any) => {
    const statusData = {
      deviceId: deviceId,
      name: device.name,
      type: device.type,
      status: updates.status || device.status,
      isRunning: updates.isRunning !== undefined ? updates.isRunning : device.isRunning,
      properties: updates.properties || device.properties
    }

    const topic = `smart/home/status/${deviceId}`
    const payload = JSON.stringify(statusData)
    publish(topic, payload)
  }

  const onMessage = (callback: (topic: string, message: Buffer) => void) => {
    if (client.value) {
      client.value.on('message', callback)
    }
  }

  return {
    client,
    isConnected,
    brokerUrl,
    connect,
    disconnect,
    subscribe,
    publish,
    publishDeviceStatus,
    onMessage
  }
})
