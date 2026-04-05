import { ref } from 'vue'
import * as THREE from 'three'

export function use3DLoader() {
  const loading = ref(false)
  const progress = ref(0)
  const error = ref<string | null>(null)

  const createLightBulb = (isOn: boolean, brightness: number, color: string) => {
    const group = new THREE.Group()
    
    // 灯泡主体（放大2倍）
    const bulbGeometry = new THREE.SphereGeometry(0.6, 32, 32)
    const bulbMaterial = new THREE.MeshStandardMaterial({
      color: isOn ? color : 0x888888,
      emissive: isOn ? color : 0x000000,
      emissiveIntensity: isOn ? brightness / 100 : 0,
      metalness: 0.3,
      roughness: 0.4
    })
    const bulb = new THREE.Mesh(bulbGeometry, bulbMaterial)
    bulb.position.y = 1.0
    group.add(bulb)
    
    // 灯座（放大2倍）
    const baseGeometry = new THREE.CylinderGeometry(0.3, 0.4, 0.6, 16)
    const baseMaterial = new THREE.MeshStandardMaterial({ 
      color: 0x333333,
      metalness: 0.8,
      roughness: 0.2
    })
    const base = new THREE.Mesh(baseGeometry, baseMaterial)
    base.position.y = 0.3
    group.add(base)
    
    // 点光源
    if (isOn) {
      const light = new THREE.PointLight(color, brightness / 30, 10)
      light.position.y = 1.0
      group.add(light)
    }
    
    return group
  }

  const createAirConditioner = (isOn: boolean, fanSpeed: string) => {
    const group = new THREE.Group()
    
    // 主机身（放大1.5倍）
    const bodyGeometry = new THREE.BoxGeometry(1.8, 0.9, 0.45)
    const bodyMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xffffff,
      metalness: 0.3,
      roughness: 0.7
    })
    const body = new THREE.Mesh(bodyGeometry, bodyMaterial)
    body.position.y = 0.75
    group.add(body)
    
    // 显示屏（放大1.5倍）
    const screenGeometry = new THREE.PlaneGeometry(0.45, 0.15)
    const screenMaterial = new THREE.MeshBasicMaterial({ 
      color: isOn ? 0x00ff00 : 0x003300
    })
    const screen = new THREE.Mesh(screenGeometry, screenMaterial)
    screen.position.set(0, 0.75, 0.24)
    group.add(screen)
    
    // 风扇叶片（放大1.5倍）
    const fanGroup = new THREE.Group()
    for (let i = 0; i < 3; i++) {
      const bladeGeometry = new THREE.BoxGeometry(0.45, 0.075, 0.03)
      const bladeMaterial = new THREE.MeshStandardMaterial({ color: 0xcccccc })
      const blade = new THREE.Mesh(bladeGeometry, bladeMaterial)
      blade.rotation.z = (i * Math.PI * 2) / 3
      fanGroup.add(blade)
    }
    fanGroup.position.set(-0.6, 0.75, 0.24)
    group.add(fanGroup)
    
    // 存储风扇组用于动画
    group.userData.fan = fanGroup
    group.userData.isOn = isOn
    group.userData.fanSpeed = fanSpeed
    
    return group
  }

  const createRefrigerator = (isOn: boolean, doorOpen: boolean) => {
    const group = new THREE.Group()
    
    // 主体（放大1.5倍）
    const bodyGeometry = new THREE.BoxGeometry(1.2, 2.4, 1.05)
    const bodyMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xeeeeee,
      metalness: 0.5,
      roughness: 0.3
    })
    const body = new THREE.Mesh(bodyGeometry, bodyMaterial)
    body.position.y = 1.2
    group.add(body)
    
    // 门（上层，放大1.5倍）
    const doorGeometry = new THREE.BoxGeometry(1.17, 1.17, 0.075)
    const doorMaterial = new THREE.MeshStandardMaterial({ 
      color: 0xffffff,
      metalness: 0.6,
      roughness: 0.2
    })
    const door = new THREE.Mesh(doorGeometry, doorMaterial)
    door.position.set(doorOpen ? -0.75 : 0, 1.8, 0.54)
    if (doorOpen) {
      door.rotation.y = Math.PI / 2
    }
    group.add(door)
    
    // 门把手（放大1.5倍）
    const handleGeometry = new THREE.CylinderGeometry(0.03, 0.03, 0.225, 8)
    const handleMaterial = new THREE.MeshStandardMaterial({ 
      color: 0x888888,
      metalness: 0.9
    })
    const handle = new THREE.Mesh(handleGeometry, handleMaterial)
    handle.rotation.z = Math.PI / 2
    handle.position.set(doorOpen ? -0.75 : 0.45, 1.8, 0.585)
    group.add(handle)
    
    // 内部光照（门开时）
    if (doorOpen && isOn) {
      const innerLight = new THREE.PointLight(0xffffee, 0.8, 3)
      innerLight.position.set(0, 1.8, 0.45)
      group.add(innerLight)
    }
    
    group.userData.door = door
    group.userData.handle = handle
    group.userData.doorOpen = doorOpen
    
    return group
  }

  return {
    loading,
    progress,
    error,
    createLightBulb,
    createAirConditioner,
    createRefrigerator
  }
}
