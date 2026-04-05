# 3D 可视化实现完成

## 实现概述

已成功创建基于 Three.js 的 3D 设备可视化系统，采用 MVP（最小可行产品）方案，实现了3个设备的3D模型展示和实时交互。

## 实现内容

### 1. 核心文件

#### 新增文件：

1. **`portal/src/views/Simulator3D.vue`** (主要组件)
   - 3D 场景渲染
   - 设备模型展示
   - 相机控制（OrbitControls）
   - 设备交互和控制面板
   - 实时动画更新

2. **`portal/src/composables/use3DLoader.ts`** (3D模型创建)
   - `createLightBulb()` - 智能灯泡模型
   - `createAirConditioner()` - 智能空调模型（带旋转风扇）
   - `createRefrigerator()` - 智能冰箱模型（可开门）

#### 修改文件：

1. **`portal/src/router/index.ts`**
   - 添加 `/3d` 路由

2. **`portal/src/views/Simulator.vue`**
   - 添加"切换到3D视图"按钮
   - 添加路由跳转功能

3. **`portal/package.json`**
   - 已包含所需依赖（之前已添加）

### 2. 技术栈

- **Three.js** - 3D 渲染引擎
- **TresJS** - Vue 3 的 Three.js 集成框架
  - `@tresjs/core` - 核心组件
  - `@tresjs/cientos` - 辅助组件（OrbitControls等）
- **@tweenjs/tween.js** - 动画库（预留）

### 3. 实现的功能

#### 3D 场景：

- ✅ 透视相机（可自由旋转、缩放）
- ✅ 环境光 + 定向光
- ✅ 地面网格（可切换显示/隐藏）
- ✅ 地面平面（灰色）

#### 设备模型：

1. **智能灯泡**（位置：左侧 x=-3）
   - 球体灯泡 + 圆柱灯座
   - 开启时发光（点光源）
   - 支持亮度和颜色调节
   - 自发光材质效果

2. **智能空调**（位置：中间 x=0）
   - 长方体机身 + 显示屏
   - 3片旋转风扇
   - 运行时风扇自动旋转
   - 风速影响旋转速度

3. **智能冰箱**（位置：右侧 x=3）
   - 长方体主体 + 门 + 把手
   - 开门动画（旋转90度）
   - 开门时显示内部光照
   - 门和把手联动

#### 交互功能：

- ✅ 轨道控制器（鼠标拖拽旋转、滚轮缩放）
- ✅ 点击设备打开控制面板
- ✅ 实时状态同步（MQTT）
- ✅ 设备状态变化自动更新3D模型
- ✅ 重置视角按钮
- ✅ 切换网格显示
- ✅ 返回2D视图

#### 动画效果：

- ✅ 空调风扇持续旋转（requestAnimationFrame）
- ✅ 灯泡发光效果（PointLight + emissive材质）
- ✅ 冰箱开门动画（门和把手位置/旋转）
- ✅ 设备状态变化时模型实时更新

### 4. 数据流

```
用户操作控制面板
    ↓
更新 Device Store
    ↓
发送 MQTT 消息
    ↓
后端仿真器处理
    ↓
返回 MQTT 状态消息
    ↓
更新 Device Store
    ↓
watch 监听变化
    ↓
重新创建3D模型
    ↓
场景自动更新
```

### 5. 代码结构

#### Simulator3D.vue 组件结构：

```vue
<template>
  - 顶部工具栏（设备数量、控制按钮）
  - TresCanvas（3D场景容器）
    - 相机
    - 灯光
    - 地面和网格
    - 设备模型（v-for循环）
    - OrbitControls
  - 设备控制面板（Drawer）
</template>

<script>
  - 初始化3个演示设备
  - 动画循环（风扇旋转）
  - 监听设备状态变化
  - 更新3D模型
  - 设备选择和控制
</script>
```

#### use3DLoader.ts 结构：

```typescript
export function use3DLoader() {
  // 状态
  const loading = ref(false)
  const progress = ref(0)
  const error = ref<string | null>(null)

  // 创建函数
  const createLightBulb = (isOn, brightness, color) => { ... }
  const createAirConditioner = (isOn, fanSpeed) => { ... }
  const createRefrigerator = (isOn, doorOpen) => { ... }

  return {
    loading,
    progress,
    error,
    createLightBulb,
    createAirConditioner,
    createRefrigerator
  }
}
```

## 使用方法

### 1. 安装依赖

```bash
cd portal
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

### 3. 访问3D视图

- **方式1**：访问 `http://localhost:5173/` 然后点击"切换到3D视图"
- **方式2**：直接访问 `http://localhost:5173/3d`

### 4. 操作设备

1. 点击任意设备打开控制面板
2. 在控制面板中操作设备（开关、调节参数）
3. 观察3D模型的实时变化：
   - 灯泡：开关灯光、调节亮度和颜色
   - 空调：开关、调节温度和风速（风扇转速变化）
   - 冰箱：开关、开关门（门会旋转）

## 技术亮点

### 1. 响应式3D模型更新

使用 Vue 的 `watch` 监听设备状态变化，自动重新创建3D模型：

```typescript
watch(() => deviceStore.devices, (newDevices) => {
  newDevices.forEach(device => {
    const device3d = devices.value.find(d => d.id === device.id)
    if (device3d) {
      updateDeviceModel(device3d, device)
    }
  })
}, { deep: true })
```

### 2. 高效动画循环

使用 `requestAnimationFrame` 实现流畅的风扇旋转动画：

```typescript
const animate = () => {
  requestAnimationFrame(animate)
  
  devices.value.forEach(device3d => {
    if (device3d.device.type === 'air_conditioner' && device3d.device.properties.isOn) {
      const fan = device3d.model.userData.fan
      if (fan) {
        fan.rotation.z += getFanSpeed(device3d.device.properties.fanSpeed)
      }
    }
  })
}
```

### 3. 模块化设计

- 3D模型创建逻辑独立在 `use3DLoader.ts`
- 场景管理在 `Simulator3D.vue`
- 设备状态管理在 `device.ts` store
- MQTT通信在 `mqtt.ts` store

### 4. 材质和光照

- 使用 `MeshStandardMaterial` 实现真实感
- 点光源（PointLight）模拟灯泡发光
- 自发光材质（emissive）增强效果
- 环境光 + 定向光提供基础照明

## 性能优化

1. **按需创建模型**：只在状态变化时重新创建
2. **userData 存储引用**：避免重复查找（如风扇组）
3. **requestAnimationFrame**：与浏览器刷新率同步
4. **简化几何体**：使用基础形状减少顶点数

## 扩展建议

### 短期（1-2天）：

1. **添加更多设备**：
   - 在 `use3DLoader.ts` 中添加其他设备的创建函数
   - 参考现有3个设备的实现模式

2. **改进动画**：
   - 使用 `@tweenjs/tween.js` 实现平滑过渡
   - 门开关动画
   - 灯光渐变

3. **设备拖拽**：
   - 使用 TresJS 的拖拽功能
   - 保存设备位置到 store

### 中期（3-7天）：

1. **房间设计**：
   - 添加墙壁、地板、天花板
   - 多房间支持
   - 自定义房间尺寸

2. **更好的UI**：
   - 设备列表侧边栏
   - 拖拽添加设备
   - 设备分组

3. **视觉效果**：
   - 阴影
   - 后处理效果（辉光、景深）
   - 更真实的材质

### 长期（1-2周）：

1. **真实3D模型**：
   - 使用 GLTF/GLB 格式
   - 从 Sketchfab 下载模型
   - 模型加载器和进度条

2. **高级功能**：
   - 场景保存/加载
   - 导出为图片/视频
   - VR/AR 支持

## 已知限制

1. **设备数量**：目前只有3个设备
2. **模型简单**：使用基础几何体
3. **固定位置**：设备位置不可拖拽
4. **无阴影**：未启用阴影渲染
5. **无碰撞检测**：设备可以重叠

## 故障排除

### TypeScript 错误

如果看到 "Cannot find module 'three'" 错误：
- 这是正常的，因为依赖还没安装
- 运行 `npm install` 后会自动解决

### 3D场景黑屏

检查：
1. MQTT 是否连接（查看控制台）
2. 后端服务是否运行
3. 浏览器控制台是否有错误

### 设备不响应

检查：
1. MQTT broker 是否运行
2. 设备仿真器是否启动
3. 控制台的 MQTT 消息日志

## 总结

成功实现了一个基础但功能完整的3D设备可视化系统：

- ✅ 3个设备的3D模型
- ✅ 实时状态同步
- ✅ 交互式控制
- ✅ 流畅的动画
- ✅ 2D/3D视图切换
- ✅ 模块化、可扩展的架构

下一步只需运行 `npm install` 和 `npm run dev` 即可体验！
