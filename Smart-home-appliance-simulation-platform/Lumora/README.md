# Lumora Android App

Lumora 是一个企业级 Android 智能家居控制应用，采用模块化架构设计，支持 35+ 种智能设备类型。

## 项目结构

```
Lumora/
├── app/                    # 应用主模块（组装层）
├── core/                   # 核心基础层
│   ├── di/                # 依赖注入配置
│   ├── data/              # 数据库、DataStore
│   └── network/           # 网络配置
├── iot/                    # IoT 通信层
│   ├── mqtt/              # MQTT 客户端
│   ├── device/            # 设备抽象
│   ├── command/           # 指令系统
│   └── state/             # 状态管理
├── data/                   # 数据访问层
│   ├── repository/        # 数据仓库
│   ├── source/            # 数据源（远程/本地）
│   └── model/             # 数据模型
├── domain/                 # 领域层
│   └── usecase/           # 业务用例
└── feature/                # 功能模块层
    ├── device-list/       # 设备列表
    ├── device-control/    # 设备控制
    ├── device-add/        # 添加设备
    ├── automation/        # 自动化场景
    └── user/              # 用户管理
```

## 技术栈

- **语言**: Kotlin
- **最低 SDK**: 24 (Android 7.0)
- **架构**: Clean Architecture + MVVM
- **依赖注入**: Hilt
- **网络**: Retrofit + OkHttp
- **数据库**: Room
- **配置存储**: DataStore
- **MQTT**: Eclipse Paho Android Service
- **异步**: Kotlin Coroutines + Flow
- **UI**: Jetpack Compose + Material Design 3

## 模块依赖关系

```
app → feature → domain → data → iot → core
```

所有模块遵循单向依赖原则，不存在循环依赖。

## 构建项目

### 前置要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.2

### 构建步骤

1. 克隆项目
2. 使用 Android Studio 打开 `Lumora` 目录
3. 等待 Gradle 同步完成
4. 运行 `./gradlew build` 构建项目
5. 运行 `./gradlew installDebug` 安装到设备

## 配置

应用需要配置以下参数才能正常运行：

- **MQTT Broker URL**: 智能家居后端 MQTT 服务器地址
- **API Base URL**: 智能家居后端 REST API 地址

这些配置可以在应用首次启动时设置，或通过设置界面修改。

## 开发规范

### 命名规范

- 所有文件名必须使用 "Lumora" 前缀
- 包名统一为 `com.company.smarthome`
- 类名使用 PascalCase
- 函数和变量使用 camelCase

### 代码风格

- 遵循 Kotlin 官方代码风格
- 使用 4 空格缩进
- 每行最大 120 字符

### 测试

- 单元测试覆盖率目标：80%
- 每个功能模块都应包含单元测试和集成测试
- 使用 JUnit 4 和 MockK 进行测试

## 许可证

Copyright © 2024 Company. All rights reserved.
