# Smart Home Frontend

智能家居仿真平台前端

## 技术栈

- Vue 3.4
- TypeScript
- Vite
- Pinia (状态管理)
- Vue Router
- Element Plus (UI 组件库)
- MQTT.js (WebSocket 连接)
- Axios (HTTP 请求)

## 项目结构

```
src/
├── main.ts                 # 应用入口
├── App.vue                 # 根组件
├── router/
│   └── index.ts           # 路由配置
├── stores/
│   ├── mqtt.ts            # MQTT 状态管理
│   └── device.ts          # 设备状态管理
├── types/
│   └── device.ts          # TypeScript 类型定义
├── api/
│   └── device.ts          # 设备 API 封装
└── views/
    ├── Dashboard.vue      # 仪表盘
    ├── RoomDesigner.vue   # 房间设计器
    ├── DeviceManage.vue   # 设备管理
    └── DeviceControl.vue  # 设备控制
```

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 开发模式

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

### 4. 预览生产版本

```bash
npm run preview
```

## 功能模块

### 仪表盘 (Dashboard)
- 设备总数统计
- 在线设备数量
- 运行中设备数量
- MQTT 连接状态
- 设备列表展示

### 设备管理 (Device Manage)
- 添加新设备
- 删除设备
- 编辑设备信息
- 启动/停止设备仿真

### 设备控制 (Device Control)
- 实时控制设备
- 查看设备状态
- 发送控制指令

### 房间设计器 (Room Designer)
- 2D 房间布局（开发中）
- 拖拽设备摆放（开发中）
- 可视化场景编排（开发中）

## 配置

### API 地址

在 `vite.config.ts` 中配置后端 API 地址：

```typescript
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

### MQTT 连接

在 `src/stores/mqtt.ts` 中配置 MQTT Broker 地址：

```typescript
const brokerUrl = ref('ws://localhost:8083/mqtt')
```

## 开发指南

### 添加新页面

1. 在 `src/views/` 下创建新的 Vue 组件
2. 在 `src/router/index.ts` 中添加路由配置
3. 在 `App.vue` 的菜单中添加导航项

### 添加新的设备类型

1. 在 `src/types/device.ts` 中添加类型定义
2. 在 `DeviceControl.vue` 中添加对应的控制面板
3. 在 `DeviceManage.vue` 的设备类型选项中添加新类型

### 状态管理

使用 Pinia 进行状态管理：

```typescript
import { useDeviceStore } from '@/stores/device'

const deviceStore = useDeviceStore()
deviceStore.addDevice(device)
```

## 依赖说明

- **vue**: Vue 3 核心库
- **vue-router**: 路由管理
- **pinia**: 状态管理
- **element-plus**: UI 组件库
- **axios**: HTTP 客户端
- **mqtt**: MQTT 客户端（WebSocket）
- **konva**: 2D 画布库（用于房间设计器）

## 浏览器支持

- Chrome >= 90
- Firefox >= 88
- Safari >= 14
- Edge >= 90
