# 智能家居平台设备扩展计划

## 概述
本文档规划了15个新设备的实现，分为5大类别，每个设备都包含完整的后端仿真器、前端控制面板和可视化效果。

---

## 📋 设备清单

### 1. 照明与氛围系统 (Lighting) - 3个设备

#### 1.1 智能变色玻璃 (Smart Window Tint)
- **设备类型**: `window_tint`
- **核心功能**: 控制玻璃透明度（0-100%）
- **数据字段**:
  - `opacity`: int (0-100) - 透明度
  - `mode`: string (Auto/Manual) - 控制模式
  - `status`: string (on/off)
- **UI效果**: 背景遮罩透明度随数值改变，模拟从全透明到磨砂私密状态
- **图形设计**: 矩形窗户框架，内部填充半透明层，透明度根据opacity值变化

#### 1.2 智能床头呼吸灯 (Sleep Aid Lamp)
- **设备类型**: `sleep_aid_lamp`
- **核心功能**: 支持睡眠辅助呼吸律动
- **数据字段**:
  - `rhythm`: string (Slow/Normal/Fast) - 呼吸频率
  - `timer`: int (分钟) - 定时关闭
  - `brightness`: int (0-100)
  - `status`: string (on/off)
- **UI效果**: 灯光图标缓慢缩小放大，模拟呼吸频率
- **图形设计**: 圆形灯体，带光晕效果，大小随呼吸节奏变化

#### 1.3 智能感应踢脚灯 (Floor Strip)
- **设备类型**: `floor_strip`
- **核心功能**: 基于人体感应的局部照明
- **数据字段**:
  - `motionDetected`: boolean - 是否检测到移动
  - `timeout`: int (秒) - 自动关闭延时
  - `brightness`: int (0-100)
  - `color`: string (HEX) - 灯光颜色
  - `status`: string (on/off)
- **UI效果**: 检测到"人移动"时，底边线条亮起渐变色
- **图形设计**: 长条形灯带，带渐变色效果，检测到移动时闪烁

---

### 2. 环境与气候系统 (Environment) - 3个设备

#### 2.1 智能开窗器 (Window Actuator)
- **设备类型**: `window_actuator`
- **核心功能**: 模拟窗户的物理开启角度
- **数据字段**:
  - `angle`: int (0-90) - 开启角度
  - `rainSensor`: boolean - 雨水传感器状态
  - `windSpeed`: int (km/h) - 风速
  - `status`: string (on/off)
- **UI效果**: 窗户图标角度改变（0-90°），并伴随风速计数值变化
- **图形设计**: 窗户框架，窗扇根据angle旋转，显示风速数值

#### 2.2 全屋空气质量监测仪 (Air Monitor)
- **设备类型**: `air_monitor`
- **核心功能**: 多维度环境数据中心
- **数据字段**:
  - `co2`: int (ppm) - 二氧化碳浓度
  - `hcho`: float (mg/m³) - 甲醛浓度
  - `aqi`: int (0-500) - 空气质量指数
  - `temperature`: float (℃)
  - `humidity`: int (%)
  - `status`: string (on/off)
- **UI效果**: 实时刷新 AQI、CO2、甲醛浓度数值，颜色根据数值变化
- **图形设计**: 圆形监测仪，中央显示AQI数值，周围显示其他参数

#### 2.3 智能电毛巾架 (Towel Heater)
- **设备类型**: `towel_heater`
- **核心功能**: 浴室环境优化
- **数据字段**:
  - `dryMode`: boolean - 烘干模式
  - `targetTemp`: int (℃) - 目标温度
  - `currentTemp`: int (℃) - 当前温度
  - `status`: string (on/off)
- **UI效果**: 开启后显示热气升腾动效
- **图形设计**: 横向毛巾架，开启时显示向上飘动的热气波纹

---

### 3. 安全与防护系统 (Security) - 3个设备

#### 3.1 智能猫眼/门铃 (Smart Doorbell)
- **设备类型**: `smart_doorbell`
- **核心功能**: 门口动态实时模拟
- **数据字段**:
  - `visitorDetected`: boolean - 是否检测到访客
  - `storageStatus`: int (%) - 存储空间
  - `lastVisitTime`: string - 最后访客时间
  - `recording`: boolean - 是否录制中
  - `status`: string (on/off)
- **UI效果**: 检测到访客时显示红色指示灯闪烁
- **图形设计**: 圆形门铃，中央摄像头，检测到访客时外圈闪烁

#### 3.2 智能保险箱 (Smart Safe)
- **设备类型**: `smart_safe`
- **核心功能**: 安全存取记录
- **数据字段**:
  - `locked`: boolean - 锁定状态
  - `attemptCount`: int - 错误尝试次数
  - `lastAccessTime`: string - 最后访问时间
  - `status`: string (on/off)
- **UI效果**: 输入错误密码时，UI 闪烁红色边框
- **图形设计**: 矩形保险箱，带密码盘，错误时边框闪红

#### 3.3 智能震动传感器 (Vibration Sensor)
- **设备类型**: `vibration_sensor`
- **核心功能**: 贴在贵重物品上
- **数据字段**:
  - `vibrationLevel`: int (0-100) - 震动强度
  - `alert`: boolean - 是否报警
  - `sensitivity`: string (Low/Medium/High) - 灵敏度
  - `status`: string (on/off)
- **UI效果**: 当数值异常时，图标震动并显示警告
- **图形设计**: 小型圆形传感器，检测到震动时图标抖动

---

### 4. 厨电与卫浴系统 (Kitchen & Bathroom) - 3个设备

#### 4.1 智能洗烘一体机 (Laundry Center)
- **设备类型**: `laundry_center`
- **核心功能**: 多阶段状态机模拟
- **数据字段**:
  - `stage`: string (Idle/Wash/Rinse/Spin/Dry) - 当前阶段
  - `remainingTime`: int (分钟) - 剩余时间
  - `temperature`: int (℃) - 水温
  - `spinSpeed`: int (rpm) - 转速
  - `status`: string (on/off)
- **UI效果**: 滚筒图标旋转动画，显示洗涤、脱水、烘干进度条
- **图形设计**: 圆形滚筒，根据stage显示不同动画效果

#### 4.2 智能蒸烤箱 (Smart Oven)
- **设备类型**: `smart_oven`
- **核心功能**: 内腔实时状态
- **数据字段**:
  - `innerTemp`: int (℃) - 内部温度
  - `targetTemp`: int (℃) - 目标温度
  - `recipeName`: string - 菜谱名称
  - `isHeating`: boolean - 是否加热中
  - `mode`: string (Steam/Bake/Grill) - 工作模式
  - `status`: string (on/off)
- **UI效果**: 内部橘色背光亮度随温度上升而加深
- **图形设计**: 矩形烤箱，内部显示加热效果，温度越高颜色越深

#### 4.3 智能浴缸 (Smart Bathtub)
- **设备类型**: `smart_bathtub`
- **核心功能**: 水位与温度自动控制
- **数据字段**:
  - `waterLevel`: int (%) - 水位百分比
  - `waterTemp`: int (℃) - 水温
  - `targetTemp`: int (℃) - 目标水温
  - `filling`: boolean - 是否正在注水
  - `status`: string (on/off)
- **UI效果**: 蓝色水位线平滑上涨
- **图形设计**: 椭圆形浴缸，内部蓝色水位根据waterLevel变化

---

### 5. 影音与娱乐系统 (Multimedia) - 3个设备

#### 5.1 智能电动幕布 (Projector Screen)
- **设备类型**: `projector_screen`
- **核心功能**: 影院模式的关键支点
- **数据字段**:
  - `dropLevel`: int (0-100) - 下降百分比
  - `autoMode`: boolean - 自动模式
  - `status`: string (on/off)
- **UI效果**: 灰色矩形块向下平滑拉伸至设定高度
- **图形设计**: 顶部卷轴，幕布根据dropLevel向下展开

#### 5.2 智能屏幕氛围灯带 (Ambilight)
- **设备类型**: `ambilight`
- **核心功能**: 同步电视画面颜色
- **数据字段**:
  - `syncMode`: string (TV/Music/Manual) - 同步模式
  - `mainColor`: string (HEX) - 主色调
  - `brightness`: int (0-100)
  - `status`: string (on/off)
- **UI效果**: 背景颜色根据电视当前"节目"自动切换
- **图形设计**: 矩形灯带，颜色根据mainColor变化，带光晕效果

#### 5.3 智能健身单车 (Smart Bike)
- **设备类型**: `smart_bike`
- **核心功能**: 运动数据上报
- **数据字段**:
  - `rpm`: int - 转速（每分钟转数）
  - `resistance`: int (1-32) - 阻力等级
  - `calories`: int (kcal) - 消耗卡路里
  - `distance`: float (km) - 骑行距离
  - `duration`: int (分钟) - 运动时长
  - `status`: string (on/off)
- **UI效果**: 显示实时转速（RPM）和消耗卡路里
- **图形设计**: 简化的单车图标，显示运动数据

---

## 🔧 实现步骤

### 阶段1: 后端Java仿真器实现
为每个设备创建对应的Simulator类，继承DeviceSimulator基类：
- 实现getStatus()方法返回设备状态
- 实现handleCommand()方法处理控制命令
- 添加设备特定的属性和逻辑
- 在SimulatorManager.java中注册设备类型

### 阶段2: 前端Vue控制面板实现
为每个设备创建对应的Control.vue组件：
- 显示设备当前状态
- 提供控制按钮和滑块
- 发送MQTT控制命令
- 实时更新设备状态

### 阶段3: 前端可视化效果实现
在Simulator.vue中添加设备图形渲染：
- 设计设备图标和外观
- 实现动画效果（呼吸、旋转、水位等）
- 根据设备状态实时更新视觉效果

### 阶段4: 类型定义和注册
- 更新device.ts类型定义
- 在DeviceControlPanel.vue中注册控制组件
- 在App.vue的测试模式中添加新设备

---

## 📝 实现注意事项

1. **Java仿真器规范**:
   - 必须实现getStatus()方法
   - 使用publishStatus()而非publishState()
   - 正确初始化status字段为"off"
   - 命令处理要完整且有日志

2. **Vue控制面板规范**:
   - 使用Element Plus组件
   - 统一的样式和布局
   - 清晰的状态显示
   - 响应式设计

3. **可视化效果规范**:
   - 使用Konva.js绘制
   - 动画要流畅自然
   - 颜色要符合设备特性
   - 尺寸要适中（30-50px）

4. **测试要求**:
   - 每个设备都要能正常添加到画布
   - 控制面板能正确显示和控制
   - MQTT通信正常
   - 动画效果正确

---

## 🎯 预期成果

完成后，平台将支持33种智能设备（原18种 + 新增15种），覆盖智能家居的所有主要场景，提供完整的仿真和可视化体验。
