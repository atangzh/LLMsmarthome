# 智能家居语音控制系统 - 前端

基于 Vue 3 + TypeScript + Element Plus 的智能家居语音控制平台前端。

## 功能特性

- ✅ 语音输入控制
- ✅ 文字输入控制
- ✅ 实时对话历史
- ✅ 设备状态监控
- ✅ 响应式设计
- ✅ 美观的 UI 界面

## 技术栈

- Vue 3
- TypeScript
- Vite
- Element Plus
- Axios
- Pinia
- Vue Router
- Web Speech API

## 快速开始

### 1. 安装依赖

```bash
cd control-platform-frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

或使用启动脚本：

```bash
start-control-frontend.bat
```

### 3. 访问应用

打开浏览器访问：http://localhost:3001

## API 配置

前端通过 Vite 代理访问后端 API：

```typescript
// vite.config.ts
server: {
  port: 3001,
  proxy: {
    '/api': {
      target: 'http://localhost:8082',
      changeOrigin: true
    }
  }
}
```

## 使用说明

### 语音控制

1. 点击"语音输入"按钮
2. 说出控制指令，例如：
   - "打开客厅的灯"
   - "把空调温度调到26度"
   - "关闭所有设备"
   - "查看设备状态"

### 文字控制

1. 在输入框中输入指令
2. 点击"发送"按钮或按回车键

### 设备状态

- 右侧显示当前设备状态
- 点击"刷新"按钮更新设备状态

## 项目结构

```
control-platform-frontend/
├── src/
│   ├── api/
│   │   └── voice.ts          # API 服务层
│   ├── router/
│   │   └── index.ts          # 路由配置
│   ├── types/
│   │   └── api.ts            # TypeScript 类型定义
│   ├── views/
│   │   └── VoiceControl.vue  # 语音控制页面
│   ├── App.vue               # 根组件
│   └── main.ts               # 入口文件
├── index.html                # HTML 模板
├── package.json              # 项目配置
├── tsconfig.json             # TypeScript 配置
├── vite.config.ts            # Vite 配置
└── README.md                 # 说明文档
```

## 浏览器支持

- Chrome/Edge (推荐)
- Firefox
- Safari

注意：语音识别功能需要浏览器支持 Web Speech API。

## 开发

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

## 注意事项

1. 确保 Java 控制平台已在运行（http://localhost:8082）
2. 确保浏览器支持 Web Speech API
3. 首次使用需要授予麦克风权限
