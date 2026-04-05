# 下一步操作指南

## ✅ 已完成

1. ✅ 创建了完整的3D实现计划 (`3D_IMPLEMENTATION_PLAN.md`)
2. ✅ 创建了模型下载指南 (`3D_MODEL_DOWNLOAD_GUIDE.md`)
3. ✅ 更新了 `package.json`，添加了Three.js相关依赖

---

## 📋 你现在需要做的事情

### 第一步：安装新依赖 (5分钟)

在 `portal` 目录下运行：

```bash
cd portal
npm install
```

这会安装：
- `three` - Three.js核心库
- `@tresjs/core` - Vue 3的Three.js集成
- `@tresjs/cientos` - Three.js辅助工具
- `@tweenjs/tween.js` - 动画库
- `@types/three` - TypeScript类型定义

### 第二步：创建模型目录 (2分钟)

在 `portal/public/` 目录下创建以下文件夹结构：

```bash
cd portal/public
mkdir models
cd models
mkdir lights environment security kitchen multimedia
```

或者在Windows命令行：
```cmd
cd portal\public
mkdir models
cd models
mkdir lights
mkdir environment
mkdir security
mkdir kitchen
mkdir multimedia
```

### 第三步：下载3D模型 (30-60分钟)

**优先下载这3个模型**（按顺序）：

#### 1. 智能灯泡
- 打开 https://sketchfab.com/search?q=light+bulb&type=models
- 筛选：Downloadable + CC0/CC-BY + glTF
- 推荐搜索：
  - "LED bulb"
  - "light bulb simple"
  - "ceiling light"
- 下载后重命名为 `ceiling_light.glb`
- 放到 `portal/public/models/lights/` 目录

#### 2. 空调
- 打开 https://sketchfab.com/search?q=air+conditioner&type=models
- 推荐搜索：
  - "split air conditioner"
  - "AC unit"
  - "wall mounted AC"
- 下载后重命名为 `air_conditioner.glb`
- 放到 `portal/public/models/environment/` 目录

#### 3. 冰箱
- 打开 https://sketchfab.com/search?q=refrigerator&type=models
- 推荐搜索：
  - "fridge"
  - "refrigerator simple"
- 下载后重命名为 `refrigerator.glb`
- 放到 `portal/public/models/kitchen/` 目录

**下载技巧**：
- 选择面数较少的模型（< 10K triangles）
- 确保有 "Download" 按钮
- 选择 glTF 格式
- 查看预览确保模型正常

---

## 🎯 完成第三步后告诉我

当你下载好这3个模型后，告诉我：

1. ✅ "我下载好了灯泡模型"
2. ✅ "我下载好了空调模型"  
3. ✅ "我下载好了冰箱模型"

然后我会立即：
1. 创建3D场景组件
2. 创建这3个设备的3D组件
3. 实现模型加载和渲染
4. 添加基础动画和光照效果
5. 集成到现有的Simulator页面

---

## ⏰ 预计时间

- 安装依赖: 5分钟
- 创建目录: 2分钟
- 下载模型: 30-60分钟
- **总计**: 约1小时

---

## 🆘 遇到问题？

### 问题1：找不到合适的免费模型
**解决方案**：
- 尝试其他关键词搜索
- 查看 Free3D.com
- 告诉我，我可以提供备用方案

### 问题2：下载的不是GLB格式
**解决方案**：
- 如果是GLTF文件夹，找里面的 `.glb` 文件
- 如果是FBX/OBJ，需要用Blender转换（我可以指导）

### 问题3：模型太大（> 10MB）
**解决方案**：
- 寻找更简单的模型
- 或者用Blender减面（我可以指导）

---

## 📝 检查清单

下载每个模型后，确认：

- [ ] 文件格式是 `.glb`
- [ ] 文件名正确（`ceiling_light.glb`, `air_conditioner.glb`, `refrigerator.glb`）
- [ ] 放在正确的目录
- [ ] 文件大小合理（< 10MB）
- [ ] 可以在 https://gltf-viewer.donmccurdy.com/ 预览

---

## 🚀 准备好了吗？

1. 运行 `npm install`
2. 创建模型目录
3. 开始下载模型

**下载好后立即告诉我，我们马上开始编码！** 💻
