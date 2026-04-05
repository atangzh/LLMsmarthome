# 3D可视化实现计划

## 项目目标
将当前的2D Canvas (Konva.js) 升级为真实的3D场景，使用Three.js渲染22个智能家居设备的3D模型，并根据设备状态实时更新模型外观和动画。

---

## 阶段1：环境搭建（1-2天）

### 1.1 安装依赖
```bash
cd portal
npm install three @types/three
npm install @tresjs/core @tresjs/cientos
npm install @tweenjs/tween.js
```

**依赖说明**：
- `three`: Three.js核心库
- `@types/three`: TypeScript类型定义
- `@tresjs/core`: Vue 3的Three.js集成框架
- `@tresjs/cientos`: Three.js辅助工具库（相机控制、加载器等）
- `@tweenjs/tween.js`: 动画补间库

### 1.2 项目结构调整
```
portal/
├── public/
│   └── models/          # 3D模型文件目录
│       ├── lights/
│       │   ├── ceiling_light.glb
│       │   ├── light_strip.glb
│       │   └── desk_lamp.glb
│       ├── environment/
│       │   ├── air_conditioner.glb
│       │   └── air_purifier.glb
│       └── ...
├── src/
│   ├── components/
│   │   ├── 3d/         # 新增：3D组件目录
│   │   │   ├── Scene3D.vue           # 3D场景容器
│   │   │   ├── Device3D.vue          # 通用3D设备组件
│   │   │   └── devices/              # 各设备3D组件
│   │   │       ├── CeilingLight3D.vue
│   │   │       ├── AirConditioner3D.vue
│   │   │       └── ...
│   │   └── controls/   # 保持不变
│   └── composables/    # 新增：组合式函数
│       ├── use3DLoader.ts    # 3D模型加载
│       ├── use3DAnimation.ts # 3D动画控制
│       └── use3DEffects.ts   # 3D特效（光照、粒子等）
```

---

## 阶段2：3D模型资源准备（3-5天）

### 2.1 模型获取方案

#### 方案A：免费模型库（推荐）
**来源**：
- Sketchfab (https://sketchfab.com) - 搜索 "smart home", "appliances"
- TurboSquid Free (https://www.turbosquid.com/Search/3D-Models/free)
- Free3D (https://free3d.com)
- CGTrader Free (https://www.cgtrader.com/free-3d-models)

**筛选标准**：
- 格式：GLB/GLTF（推荐）或FBX（需转换）
- 许可：CC0或免费商用
- 面数：< 10K三角面（性能考虑）
- 包含材质和纹理

#### 方案B：使用Three.js几何体创建简化模型
如果找不到合适的模型，可以用代码创建基础几何体：
```javascript
// 示例：创建简单的灯泡模型
const bulbGeometry = new THREE.SphereGeometry(0.5, 32, 32)
const bulbMaterial = new THREE.MeshStandardMaterial({ 
  color: 0xffff00,
  emissive: 0xffff00,
  emissiveIntensity: 0.5
})
```

#### 方案C：AI生成（实验性）
- 使用Meshy.ai、Rodin等AI工具生成3D模型
- 输入文字描述生成模型

### 2.2 模型优化
下载的模型需要优化：
1. **格式转换**：使用Blender转换为GLB格式
2. **减面**：使用Blender的Decimate修改器减少面数
3. **纹理压缩**：压缩贴图到合理大小（512x512或1024x1024）
4. **中心点调整**：确保模型中心点在底部中心

### 2.3 模型清单（22个设备）

| 设备类型 | 模型文件 | 动画需求 | 特效需求 |
|---------|---------|---------|---------|
| 智能顶灯 | ceiling_light.glb | 无 | 发光材质 |
| 智能灯带 | light_strip.glb | 无 | RGB发光 |
| 智能台灯 | desk_lamp.glb | 无 | 发光 + 阴影 |
| 智能窗帘 | curtain.glb | 开合动画 | 布料材质 |
| 智能空调 | air_conditioner.glb | 风扇旋转 | 气流粒子 |
| 空气净化器 | air_purifier.glb | 风扇旋转 | 粒子效果 |
| 加湿器 | humidifier.glb | 无 | 水雾粒子 |
| 电暖器 | heater.glb | 无 | 热浪效果 |
| 智能门锁 | smart_lock.glb | 锁舌动画 | 金属材质 |
| 智能摄像头 | camera.glb | 云台旋转 | 镜头反光 |
| 烟雾探测器 | smoke_detector.glb | 无 | 报警闪光 |
| 人体感应器 | motion_sensor.glb | 无 | 扫描光束 |
| 水浸传感器 | water_leak_sensor.glb | 无 | 警报灯 |
| 门窗磁感器 | door_sensor.glb | 无 | 指示灯 |
| 智能冰箱 | refrigerator.glb | 门开关 | 内部光照 |
| 智能热水器 | water_heater.glb | 无 | 加热指示 |
| 智能洗衣机 | washing_machine.glb | 滚筒旋转 | 水流效果 |
| 智能咖啡机 | coffee_maker.glb | 无 | 蒸汽效果 |
| 智能马桶 | smart_toilet.glb | 盖板动画 | 水流 |
| 智能电视 | smart_tv.glb | 无 | 屏幕发光 |
| 智能音箱 | smart_speaker.glb | 无 | 音波效果 |
| 智能魔镜 | smart_mirror.glb | 无 | 屏幕显示 |

---

## 阶段3：核心3D组件开发（5-7天）

### 3.1 Scene3D.vue - 3D场景容器
**功能**：
- 创建Three.js场景、相机、渲染器
- 添加环境光照
- 实现相机控制（OrbitControls）
- 添加地面网格
- 处理窗口resize

### 3.2 Device3D.vue - 通用设备组件
**功能**：
- 加载GLB模型
- 处理模型位置、旋转、缩放
- 实现拖拽移动
- 点击选中效果
- 状态指示器（发光边框）

### 3.3 各设备专属3D组件
每个设备一个组件，继承Device3D，添加特定功能：

**示例：CeilingLight3D.vue**
```vue
<template>
  <TresGroup :position="position">
    <!-- 灯泡模型 -->
    <primitive :object="model" />
    
    <!-- 点光源（开启时） -->
    <TresPointLight 
      v-if="isOn"
      :intensity="brightness / 100"
      :color="lightColor"
      :distance="5"
    />
    
    <!-- 光晕效果 -->
    <TresMesh v-if="isOn">
      <TresSphereGeometry :args="[0.6, 32, 32]" />
      <TresMeshBasicMaterial 
        :color="lightColor"
        :transparent="true"
        :opacity="0.3"
      />
    </TresMesh>
  </TresGroup>
</template>
```

---

## 阶段4：动画系统开发（3-4天）

### 4.1 基础动画
- 旋转动画（风扇、滚筒）
- 开关动画（门、盖板）
- 缩放动画（呼吸灯效果）

### 4.2 粒子系统
- 气流粒子（空调、净化器）
- 水雾粒子（加湿器）
- 蒸汽粒子（咖啡机）
- 烟雾粒子（烟雾探测器）

### 4.3 光照效果
- 动态点光源（灯具）
- 聚光灯（台灯）
- 环境光变化
- 阴影实时计算

---

## 阶段5：状态同步与交互（2-3天）

### 5.1 MQTT状态同步
- 监听设备状态变化
- 更新3D模型材质
- 触发动画
- 更新光照

### 5.2 交互功能
- 点击设备打开控制面板
- 拖拽移动设备
- 相机视角切换
- 缩放和旋转场景

---

## 阶段6：性能优化（2-3天）

### 6.1 渲染优化
- LOD（细节层次）系统
- 视锥剔除
- 实例化渲染（相同设备）
- 纹理压缩

### 6.2 加载优化
- 模型懒加载
- 加载进度显示
- 模型缓存
- 压缩资源

---

## 阶段7：测试与调试（2-3天）

### 7.1 功能测试
- 所有设备模型加载
- 状态变化正确反映
- 动画流畅运行
- 交互响应正常

### 7.2 性能测试
- 多设备同时渲染
- 帧率监控（目标60fps）
- 内存占用
- 加载时间

---

## 技术难点与解决方案

### 难点1：3D模型资源获取
**解决方案**：
1. 优先使用免费模型库
2. 如果找不到，使用几何体创建简化版
3. 后期可以逐步替换为更精美的模型

### 难点2：性能问题
**解决方案**：
1. 限制场景中设备数量（< 20个）
2. 使用LOD系统
3. 关闭不必要的阴影
4. 降低粒子数量

### 难点3：动画复杂度
**解决方案**：
1. 先实现基础动画（旋转、缩放）
2. 粒子效果使用简化版
3. 复杂动画可以用预制动画

### 难点4：学习曲线
**解决方案**：
1. 使用TresJS简化Three.js开发
2. 参考官方示例
3. 逐步实现，先简单后复杂

---

## 开发优先级

### P0（必须实现）
1. 3D场景基础搭建
2. 模型加载系统
3. 基础交互（拖拽、点击）
4. 状态同步（开关、颜色）

### P1（重要）
1. 基础动画（旋转）
2. 光照效果
3. 相机控制优化
4. 性能优化

### P2（可选）
1. 粒子系统
2. 复杂动画
3. 高级材质效果
4. 后处理效果（辉光、景深）

---

## 预期效果演示

### 智能灯示例
```
关闭状态：
- 灰色材质
- 无光源
- 无发光效果

开启状态：
- 黄色发光材质
- 点光源照亮周围
- 光晕效果
- 亮度可调（0-100%）
- 颜色可变（RGB）
```

### 空调示例
```
关闭状态：
- 静止模型
- 无动画

运行状态：
- 风扇叶片旋转（速度根据风速调整）
- 出风口有蓝色粒子（制冷）或红色粒子（制热）
- 显示屏显示温度数字
- 指示灯发光
```

---

## 时间估算

| 阶段 | 工作量 | 时间 |
|------|--------|------|
| 环境搭建 | 简单 | 1-2天 |
| 模型准备 | 中等 | 3-5天 |
| 核心组件 | 复杂 | 5-7天 |
| 动画系统 | 复杂 | 3-4天 |
| 状态同步 | 中等 | 2-3天 |
| 性能优化 | 中等 | 2-3天 |
| 测试调试 | 简单 | 2-3天 |
| **总计** | - | **18-27天** |

---

## 下一步行动

### 立即开始：
1. ✅ 安装Three.js相关依赖
2. ✅ 创建3D组件目录结构
3. ✅ 开发Scene3D.vue基础场景
4. ⏳ 寻找/创建第一个3D模型（建议从灯开始）

### 需要你的决定：
1. **模型获取方式**：自己找免费模型 or 我帮你创建简化几何体？
2. **开发顺序**：先做哪几个设备？（建议：灯、空调、冰箱）
3. **效果要求**：追求真实感 or 性能优先？

---

## 参考资源

### 学习资料
- Three.js官方文档: https://threejs.org/docs/
- TresJS文档: https://tresjs.org/
- Three.js示例: https://threejs.org/examples/

### 模型资源
- Sketchfab: https://sketchfab.com/
- Free3D: https://free3d.com/
- TurboSquid: https://www.turbosquid.com/

### 工具
- Blender (模型编辑): https://www.blender.org/
- glTF Viewer (模型预览): https://gltf-viewer.donmccurdy.com/

---

准备好开始了吗？我们从第一步开始！
