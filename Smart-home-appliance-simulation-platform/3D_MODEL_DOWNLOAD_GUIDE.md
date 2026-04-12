# 3D模型下载指南

## 模型要求

### 格式要求
- ✅ **推荐格式**: GLB 或 GLTF
- ⚠️ **可接受**: FBX, OBJ (需要转换)
- ❌ **不推荐**: 3DS, MAX, BLEND (需要Blender转换)

### 质量要求
- **面数**: < 10,000 三角面（性能考虑）
- **纹理**: 包含材质和贴图
- **尺寸**: 模型应该是合理比例
- **中心点**: 底部中心（方便放置）

### 许可要求
- ✅ CC0 (公共领域)
- ✅ CC-BY (署名)
- ✅ 免费商用
- ❌ 避免仅供个人使用的模型

---

## 推荐下载网站

### 1. Sketchfab (最推荐)
🔗 https://sketchfab.com/

**搜索关键词**:
- 照明: "light bulb", "ceiling light", "lamp", "LED strip"
- 环境: "air conditioner", "air purifier", "humidifier", "heater"
- 安全: "door lock", "security camera", "smoke detector", "sensor"
- 厨电: "refrigerator", "washing machine", "coffee maker", "toilet"
- 影音: "smart TV", "speaker", "smart mirror"

**筛选设置**:
1. 点击 "Filters"
2. 勾选 "Downloadable"
3. 选择 "Animated" (如果需要动画)
4. License: 选择 "CC0" 或 "CC-BY"
5. Format: 选择 "glTF"

**下载步骤**:
1. 找到合适的模型
2. 点击 "Download 3D Model"
3. 选择 "glTF" 或 "Original format (glTF)"
4. 解压文件

### 2. Free3D
🔗 https://free3d.com/

**优点**: 完全免费，无需注册
**搜索**: "home appliances", "smart home"

### 3. TurboSquid Free
🔗 https://www.turbosquid.com/Search/3D-Models/free

**优点**: 高质量模型
**缺点**: 需要注册

### 4. CGTrader Free
🔗 https://www.cgtrader.com/free-3d-models

**优点**: 模型质量好
**搜索**: "household appliances"

---

## 模型清单（按优先级）

### 🔴 优先级 P0 (先下载这3个)

#### 1. 智能灯泡 / 吊灯
**搜索词**: "light bulb", "ceiling light", "pendant light"
**Sketchfab推荐**:
- https://sketchfab.com/search?q=light+bulb&type=models
- 寻找简单的灯泡模型，最好有发光材质

**要求**:
- 简单几何形状
- 包含发光部分
- 面数 < 5000

**保存位置**: `portal/public/models/lights/ceiling_light.glb`

#### 2. 空调
**搜索词**: "air conditioner", "AC unit", "split AC"
**要求**:
- 壁挂式或立式空调
- 最好有风扇叶片（可动画）
- 面数 < 10000

**保存位置**: `portal/public/models/environment/air_conditioner.glb`

#### 3. 冰箱
**搜索词**: "refrigerator", "fridge"
**要求**:
- 双门或单门冰箱
- 最好有门开关动画
- 面数 < 15000

**保存位置**: `portal/public/models/kitchen/refrigerator.glb`

---

### 🟡 优先级 P1 (第二批)

#### 4. 智能灯带
**搜索词**: "LED strip", "light strip"
**保存位置**: `portal/public/models/lights/light_strip.glb`

#### 5. 台灯
**搜索词**: "desk lamp", "table lamp"
**保存位置**: `portal/public/models/lights/desk_lamp.glb`

#### 6. 窗帘
**搜索词**: "curtain", "window curtain"
**保存位置**: `portal/public/models/lights/curtain.glb`

#### 7. 空气净化器
**搜索词**: "air purifier", "air cleaner"
**保存位置**: `portal/public/models/environment/air_purifier.glb`

#### 8. 加湿器
**搜索词**: "humidifier"
**保存位置**: `portal/public/models/environment/humidifier.glb`

---

### 🟢 优先级 P2 (第三批)

#### 9-14. 安全设备
- 智能门锁: "smart lock", "door lock"
- 摄像头: "security camera", "CCTV"
- 烟雾探测器: "smoke detector"
- 人体感应器: "motion sensor", "PIR sensor"
- 水浸传感器: "water sensor"
- 门窗磁感器: "door sensor"

**保存位置**: `portal/public/models/security/`

#### 15-19. 厨电卫浴
- 热水器: "water heater"
- 洗衣机: "washing machine"
- 咖啡机: "coffee maker"
- 智能马桶: "smart toilet"

**保存位置**: `portal/public/models/kitchen/`

#### 20-22. 影音设备
- 智能电视: "smart TV", "flat screen TV"
- 音箱: "smart speaker", "speaker"
- 魔镜: "smart mirror"

**保存位置**: `portal/public/models/multimedia/`

---

## 模型转换（如果需要）

### 如果下载的是FBX或OBJ格式

#### 使用Blender转换为GLB:

1. **安装Blender** (免费)
   - 下载: https://www.blender.org/download/
   
2. **导入模型**
   - 打开Blender
   - File → Import → FBX/OBJ
   - 选择你的模型文件

3. **优化模型** (可选)
   - 选中模型
   - 右侧面板 → Modifiers → Add Modifier → Decimate
   - 调整 Ratio 到 0.5 (减少50%面数)
   - Apply

4. **导出为GLB**
   - File → Export → glTF 2.0 (.glb/.gltf)
   - Format: 选择 "glTF Binary (.glb)"
   - 勾选 "Remember Export Settings"
   - Export glTF 2.0

---

## 模型放置规范

### 目录结构
```
portal/public/models/
├── lights/
│   ├── ceiling_light.glb
│   ├── light_strip.glb
│   ├── desk_lamp.glb
│   └── curtain.glb
├── environment/
│   ├── air_conditioner.glb
│   ├── air_purifier.glb
│   ├── humidifier.glb
│   └── heater.glb
├── security/
│   ├── smart_lock.glb
│   ├── camera.glb
│   ├── smoke_detector.glb
│   ├── motion_sensor.glb
│   ├── water_leak_sensor.glb
│   └── door_sensor.glb
├── kitchen/
│   ├── refrigerator.glb
│   ├── water_heater.glb
│   ├── washing_machine.glb
│   ├── coffee_maker.glb
│   └── smart_toilet.glb
└── multimedia/
    ├── smart_tv.glb
    ├── smart_speaker.glb
    └── smart_mirror.glb
```

### 命名规范
- 全部小写
- 使用下划线分隔
- 与设备类型名称一致
- 例如: `air_conditioner.glb`, `smart_lock.glb`

---

## 模型检查清单

下载完每个模型后，检查：

- [ ] 文件格式是 .glb 或 .gltf
- [ ] 文件大小 < 5MB (理想情况)
- [ ] 在 https://gltf-viewer.donmccurdy.com/ 预览正常
- [ ] 模型朝向正确（正面朝前）
- [ ] 模型大小合理（不要太大或太小）
- [ ] 包含材质和纹理
- [ ] 文件名正确

---

## 快速开始

### 最小可行方案
如果你想快速看到效果，只需下载这3个模型：

1. **灯泡** - 最简单，效果明显
2. **空调** - 中等复杂度，有动画
3. **冰箱** - 较复杂，展示完整功能

下载好这3个后，我们就可以开始开发了！

---

## 备用方案

如果实在找不到合适的免费模型，可以考虑：

### 方案1: 使用占位符
我可以先用简单几何体创建占位符，你后续替换真实模型

### 方案2: AI生成
使用 Meshy.ai 或 Rodin 等AI工具生成模型（可能需要付费）

### 方案3: 购买模型包
TurboSquid 等网站有完整的家电模型包（约$50-200）

---

## 需要帮助？

如果在下载或转换过程中遇到问题：
1. 截图给我看
2. 告诉我具体是哪个设备
3. 我会提供具体的解决方案

---

## 下载完成后

当你下载好模型后，告诉我：
1. 下载了哪些设备的模型
2. 文件格式是什么
3. 是否需要转换

然后我会立即开始编写对应的3D组件代码！

**现在就去下载前3个模型吧！** 🚀
