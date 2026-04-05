# 3D 可视化 - 下一步操作指南

## 已完成 ✅

1. ✅ 添加 Three.js 依赖到 package.json
2. ✅ 创建 `use3DLoader.ts` composable（3D模型创建函数）
3. ✅ 创建 `Simulator3D.vue` 3D场景组件
4. ✅ 更新路由配置，添加 `/3d` 路由
5. ✅ 在2D视图添加"切换到3D视图"按钮

## 需要执行的操作

### 1. 安装依赖

在 `portal` 目录下运行：

```bash
cd portal
npm install
```

这将安装以下依赖：
- three (Three.js 核心库)
- @tresjs/core (Vue 3 的 Three.js 集成)
- @tresjs/cientos (Three.js 辅助组件)
- @tweenjs/tween.js (动画库)
- @types/three (TypeScript 类型定义)

### 2. 启动开发服务器

```bash
npm run dev
```

### 3. 访问3D视图

有两种方式访问3D视图：

1. **从2D视图切换**：
   - 访问 `http://localhost:5173/`
   - 点击顶部工具栏的"切换到3D视图"按钮

2. **直接访问**：
   - 访问 `http://localhost:5173/3d`

## 当前功能

### 3D场景包含：

1. **3个演示设备**：
   - 智能灯泡（左侧）- 可开关、调节亮度和颜色
   - 智能空调（中间）- 可开关、调节温度和风速，风扇会旋转
   - 智能冰箱（右侧）- 可开关、开关门

2. **交互功能**：
   - 鼠标拖拽旋转视角
   - 滚轮缩放
   - 点击设备打开控制面板
   - 实时状态同步（通过MQTT）

3. **视觉效果**：
   - 灯泡开启时会发光
   - 空调运行时风扇会旋转
   - 冰箱开门时显示内部光照
   - 地面网格和阴影

## 已知问题和限制

### 当前限制：

1. **只有3个设备**：目前只实现了灯泡、空调、冰箱的3D模型
2. **简化的几何体**：使用基础几何体（球体、立方体、圆柱体）构建
3. **基础动画**：只有风扇旋转和灯光效果
4. **固定位置**：设备位置是固定的，不能拖拽移动

### TypeScript 错误：

如果看到 TypeScript 错误（如 "Cannot find module 'three'"），这是正常的，因为依赖还没有安装。运行 `npm install` 后错误会消失。

## 下一步扩展（可选）

如果你想进一步完善3D视图，可以考虑：

### 短期改进：

1. **添加更多设备**：
   - 为其他22个设备创建3D模型
   - 在 `use3DLoader.ts` 中添加对应的创建函数

2. **设备拖拽**：
   - 实现3D场景中的设备拖拽功能
   - 保存设备位置

3. **更好的动画**：
   - 使用 @tweenjs/tween.js 添加平滑过渡
   - 门开关动画
   - 灯光渐变效果

### 长期改进：

1. **房间设计器**：
   - 添加墙壁、门窗
   - 自定义房间布局
   - 多房间支持

2. **真实3D模型**：
   - 使用 GLTF/GLB 格式的真实3D模型
   - 从 Sketchfab 或其他平台下载模型
   - 更逼真的外观和材质

3. **高级交互**：
   - VR/AR 支持
   - 第一人称视角
   - 物理引擎集成

## 故障排除

### 问题1：npm install 失败

**解决方案**：
```bash
# 清除缓存
npm cache clean --force

# 删除 node_modules 和 package-lock.json
rm -rf node_modules package-lock.json

# 重新安装
npm install
```

### 问题2：3D场景是黑屏

**可能原因**：
- MQTT 未连接
- 设备模型创建失败
- 相机位置不正确

**解决方案**：
- 检查浏览器控制台的错误信息
- 确保后端 Spring Boot 服务正在运行
- 确保 MQTT broker 正在运行

### 问题3：设备不响应操作

**可能原因**：
- MQTT 消息未正确发送/接收
- 设备状态未同步

**解决方案**：
- 检查 MQTT 连接状态
- 查看浏览器控制台的 MQTT 消息日志
- 确认后端设备仿真器正在运行

## 技术架构

```
Simulator3D.vue (3D场景)
    ↓
use3DLoader.ts (3D模型创建)
    ↓
Three.js (3D渲染)
    ↓
TresJS (Vue集成)
    ↓
MQTT (实时通信)
    ↓
Spring Boot (后端仿真器)
```

## 文件结构

```
portal/
├── src/
│   ├── views/
│   │   ├── Simulator.vue (2D视图)
│   │   └── Simulator3D.vue (3D视图) ← 新增
│   ├── composables/
│   │   └── use3DLoader.ts (3D模型) ← 新增
│   ├── router/
│   │   └── index.ts (路由配置) ← 已更新
│   └── ...
└── package.json ← 已更新
```

## 总结

现在你有了一个基础的3D可视化系统，可以：
- 查看3个设备的3D模型
- 通过控制面板操作设备
- 看到实时的状态变化（灯光、风扇旋转等）
- 在2D和3D视图之间切换

运行 `npm install` 然后 `npm run dev` 就可以开始使用了！
