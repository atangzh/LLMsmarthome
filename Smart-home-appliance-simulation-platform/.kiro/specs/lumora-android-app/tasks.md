# Implementation Plan: Lumora Android App

## Overview

本实现计划将 Lumora Android 应用的设计转换为可执行的开发任务。采用自底向上的实现策略，从核心基础层开始，逐步构建 IoT 层、数据层、领域层，最后实现功能模块层。每个任务都包含具体的实现目标和需求引用，确保完整的需求追溯性。

## Tasks

- [x] 1. 项目初始化与 Core 层基础设施
  - 创建 Android 项目，包名 com.company.smarthome
  - 配置 Gradle 多模块结构（app, core, iot, data, domain, feature）
  - 添加核心依赖：Hilt, Retrofit, Room, DataStore, Coroutines, Compose
  - 配置 Hilt 依赖注入
  - _Requirements: 1.1, 1.2, 1.3, 1.4, 1.5, 1.6_

- [ ] 2. Core 层网络模块实现
  - [x] 2.1 实现 LumoraNetworkModule
    - 创建 Retrofit 实例配置
    - 实现 OkHttp 拦截器（日志、认证、错误处理）
    - 定义 LumoraApiService 接口
    - _Requirements: 2.1_
  
  - [ ]* 2.2 编写网络模块单元测试
    - 使用 MockWebServer 测试 API 调用
    - 测试错误处理和重试逻辑
    - _Requirements: 2.1_

- [ ] 3. Core 层数据库模块实现
  - [x] 3.1 实现 LumoraDatabaseModule
    - 定义 LumoraDeviceEntity, LumoraDeviceStateEntity, LumoraAutomationRuleEntity
    - 实现 LumoraDeviceDao, LumoraDeviceStateDao, LumoraAutomationDao
    - 配置 Room 数据库
    - _Requirements: 2.2_
  
  - [ ]* 3.2 编写数据库模块单元测试
    - 测试 DAO 的 CRUD 操作
    - 测试 Flow 响应式查询
    - _Requirements: 2.2_

- [ ] 4. Core 层 DataStore 模块实现
  - [x] 4.1 实现 LumoraPreferences
    - 配置 DataStore
    - 实现认证令牌存储和读取
    - 实现 MQTT 配置存储
    - _Requirements: 2.3_
  
  - [ ]* 4.2 编写 DataStore 属性测试
    - **Property 1: 配置持久化往返一致性**
    - **验证需求: 2.3**
  
  - [ ]* 4.3 编写认证令牌属性测试
    - **Property 31: 认证令牌安全存储往返一致性**
    - **验证需求: 13.2**


- [ ] 5. Core 层 UI 基础组件
  - [x] 5.1 实现 LumoraBaseActivity
    - 创建基础 Activity 类
    - 实现通用错误处理
    - 配置 Compose 主题
    - _Requirements: 2.4, 20.1, 20.2_
  
  - [x] 5.2 实现通用 UI 组件
    - 创建 LumoraButton, LumoraTextField, LumoraCard 等组件
    - 实现 Material Design 3 主题
    - 支持明暗主题切换
    - _Requirements: 2.4, 20.1, 20.2_

- [ ] 6. Core 层日志模块
  - [x] 6.1 实现 LumoraLogger
    - 配置 Timber 或自定义日志系统
    - 实现日志级别控制
    - 实现崩溃报告集成（Firebase Crashlytics）
    - _Requirements: 2.6, 18.4, 18.6_

- [ ] 7. IoT 层设备抽象实现
  - [x] 7.1 定义设备接口和数据类
    - 实现 LumoraBaseDevice 接口
    - 实现 LumoraDeviceState 密封类及子类
    - 实现具体设备类型（Light, AirConditioner, Curtain 等）
    - 定义 LumoraConnectionStatus 枚举
    - _Requirements: 3.1, 3.2, 3.5_
  
  - [ ]* 7.2 编写设备扩展性属性测试
    - **Property 3: IoT 层支持扩展性**
    - **Property 4: 新设备类型添加不修改现有类**
    - **验证需求: 3.3, 3.4**

- [ ] 8. IoT 层 MQTT 客户端实现
  - [x] 8.1 实现 LumoraMqttClient
    - 集成 Eclipse Paho Android Service
    - 实现连接、断开、订阅、发布方法
    - 实现消息 Flow 和连接状态 Flow
    - 实现回调处理
    - _Requirements: 4.1, 4.2_
  
  - [ ]* 8.2 编写 MQTT 消息属性测试
    - **Property 2: MQTT 消息发送与接收**
    - **验证需求: 4.1**
  
  - [ ]* 8.3 编写心跳机制属性测试
    - **Property 5: 心跳机制定期发送**
    - **验证需求: 4.6**

- [ ] 9. IoT 层状态存储实现
  - [x] 9.1 实现 LumoraStateStore
    - 实现状态缓存（MutableStateFlow）
    - 实现 MQTT 消息监听和状态更新
    - 实现本地数据库持久化
    - 实现状态观察方法
    - _Requirements: 6.1, 6.2, 6.4_
  
  - [ ]* 9.2 编写状态解析属性测试
    - **Property 3: 设备状态消息解析往返一致性**
    - **验证需求: 4.3, 14.6**
  
  - [ ]* 9.3 编写状态维护属性测试
    - **Property 9: 设备状态维护一致性**
    - **Property 10: 设备状态通过 Flow 响应式更新**
    - **验证需求: 6.1, 6.2, 6.6**
  
  - [ ]* 9.4 编写状态更新属性测试
    - **Property 11: MQTT 状态更新立即反映**
    - **验证需求: 6.3, 17.5**
  
  - [ ]* 9.5 编写状态缓存属性测试
    - **Property 12: 设备状态本地缓存往返一致性**
    - **Property 13: 应用重启后状态恢复**
    - **验证需求: 6.4, 6.5**

- [ ] 10. IoT 层指令系统实现
  - [x] 10.1 定义指令类型
    - 实现 LumoraDeviceCommand 密封类
    - 实现具体指令类（TurnOn, TurnOff, SetValue）
    - _Requirements: 5.1, 5.2_
  
  - [x] 10.2 实现 LumoraCommandSender
    - 实现指令队列（Channel）
    - 实现指令序列化
    - 实现 MQTT 发布逻辑
    - 实现指令处理器协程
    - _Requirements: 5.3, 5.4, 5.5, 5.6_
  
  - [ ]* 10.3 编写指令序列化属性测试
    - **Property 6: 指令序列化往返一致性**
    - **验证需求: 5.3**
  
  - [ ]* 10.4 编写指令队列属性测试
    - **Property 7: 指令队列顺序执行**
    - **Property 8: 指令执行状态反馈**
    - **验证需求: 5.4, 5.5, 5.6**

- [ ] 11. IoT 层连接管理实现
  - [x] 11.1 实现 LumoraConnectionManager
    - 实现连接和断开方法
    - 实现连接状态观察
    - 实现指数退避重连逻辑
    - 实现重连次数限制
    - _Requirements: 4.5, 15.1, 15.2, 15.3_
  
  - [ ]* 11.2 编写连接管理属性测试
    - **Property 4: MQTT 连接丢失时自动重连**
    - **Property 37: 指数退避重连策略**
    - **Property 38: 重连次数限制**
    - **验证需求: 4.5, 15.2, 15.3**

- [ ] 12. IoT 层设备管理器实现
  - [ ] 12.1 实现 LumoraDeviceManager
    - 实现设备列表观察（combine 多个 Flow）
    - 实现单个设备观察
    - 实现发送指令方法
    - 实现刷新设备列表方法
    - 实现添加/移除设备方法
    - _Requirements: 7.1, 7.2, 7.3, 7.4, 7.5_
  
  - [ ]* 12.2 编写设备管理器属性测试
    - **Property 14: DeviceManager 缓存优先返回**
    - **Property 15: 设备生命周期管理完整性**
    - **验证需求: 7.4, 7.5**

- [ ] 13. Checkpoint - 确保 IoT 层测试通过
  - 运行所有 IoT 层单元测试和属性测试
  - 确认所有测试通过，如有问题请询问用户

- [ ] 14. Data 层数据源实现
  - [ ] 14.1 实现 LumoraRemoteDataSource
    - 实现 API 调用方法
    - 实现 DTO 到 Domain 模型转换
    - 实现错误处理
    - _Requirements: 8.2, 14.2_
  
  - [ ] 14.2 实现 LumoraLocalDataSource
    - 实现数据库访问方法
    - 实现 Entity 到 Domain 模型转换
    - 实现 Flow 响应式查询
    - _Requirements: 8.2_

- [ ] 15. Data 层 Repository 实现
  - [ ] 15.1 实现 LumoraDeviceRepository
    - 实现离线优先策略
    - 实现数据同步逻辑
    - 实现缓存管理
    - 协调远程和本地数据源
    - _Requirements: 8.1, 8.2, 8.4, 8.5, 8.6_
  
  - [ ]* 15.2 编写 Repository 属性测试
    - **Property 16: Repository 离线时返回缓存数据**
    - **Property 17: 网络恢复后数据同步**
    - **Property 18: 离线优先策略**
    - **验证需求: 8.4, 8.5, 8.6**
  
  - [ ]* 15.3 编写缓存属性测试
    - **Property 40: 设备列表本地缓存**
    - **Property 41: 设备状态本地缓存**
    - **Property 42: 缓存过期策略**
    - **验证需求: 16.1, 16.2, 16.5**

- [ ] 16. Domain 层 Use Case 实现
  - [ ] 16.1 实现设备相关 Use Case
    - 实现 LumoraGetDevicesUseCase
    - 实现 LumoraSendCommandUseCase
    - 实现 LumoraAddDeviceUseCase
    - 实现 LumoraObserveDeviceStateUseCase
    - _Requirements: 7.1, 7.2, 7.3_
  
  - [ ]* 16.2 编写 Use Case 单元测试
    - 测试每个 Use Case 的业务逻辑
    - 使用 Mock 验证依赖调用
    - _Requirements: 7.1, 7.2, 7.3_

- [ ] 17. Feature 层 - 设备列表模块
  - [ ] 17.1 实现 LumoraDeviceListViewModel
    - 实现设备列表状态管理
    - 实现刷新逻辑
    - 实现错误处理
    - _Requirements: 9.1, 9.2, 9.3, 9.4_
  
  - [ ] 17.2 实现 LumoraDeviceListScreen
    - 实现 Compose UI
    - 实现设备列表展示
    - 实现下拉刷新
    - 实现设备分组
    - 实现空状态展示
    - _Requirements: 9.1, 9.2, 9.3, 9.4, 9.5, 9.6, 9.7_
  
  - [ ]* 17.3 编写设备列表属性测试
    - **Property 19: 设备列表显示完整性**
    - **Property 20: 设备状态变化自动更新 UI**
    - **Property 21: 设备分组正确性**
    - **验证需求: 9.1, 9.2, 9.3, 9.6**

- [ ] 18. Feature 层 - 设备控制模块
  - [ ] 18.1 实现 LumoraDeviceControlViewModel
    - 实现设备状态观察
    - 实现控制指令发送
    - 实现加载状态管理
    - 实现错误处理和状态回滚
    - _Requirements: 10.1, 10.5, 10.6, 10.7_
  
  - [ ] 18.2 实现设备特定控制组件
    - 实现 LumoraLightControl（开关、亮度、颜色）
    - 实现 LumoraAirConditionerControl（开关、温度、模式）
    - 实现 LumoraCurtainControl（开关、位置）
    - _Requirements: 10.2, 10.3, 10.4_
  
  - [ ] 18.3 实现 LumoraDeviceControlScreen
    - 实现 Compose UI
    - 根据设备类型动态显示控制组件
    - 实现加载指示器
    - 实现错误提示
    - _Requirements: 10.1, 10.2, 10.3, 10.4, 10.5, 10.6, 10.7_
  
  - [ ]* 18.4 编写设备控制属性测试
    - **Property 22: 设备控制界面类型匹配**
    - **Property 23: 设备设置变更立即发送指令**
    - **Property 24: 指令发送时显示加载状态**
    - **Property 25: 指令失败时 UI 状态回滚**
    - **验证需求: 10.1, 10.5, 10.6, 10.7**

- [ ] 19. Feature 层 - 添加设备模块
  - [ ] 19.1 实现 LumoraAddDeviceViewModel
    - 实现设备 ID 验证逻辑
    - 实现设备添加逻辑
    - 实现错误处理
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6_
  
  - [ ] 19.2 实现 LumoraAddDeviceScreen
    - 实现设备类型选择 UI
    - 实现设备 ID 输入 UI
    - 实现验证和添加流程
    - 实现成功/失败反馈
    - _Requirements: 11.1, 11.2, 11.3, 11.4, 11.5, 11.6_
  
  - [ ]* 19.3 编写添加设备属性测试
    - **Property 26: 设备 ID 添加验证**
    - **Property 27: 验证成功的设备添加到列表**
    - **验证需求: 11.2, 11.3, 11.4**

- [ ] 20. Feature 层 - 自动化模块
  - [ ] 20.1 实现自动化规则数据模型
    - 定义 LumoraAutomationRule 数据类
    - 定义触发器类型（时间、设备状态）
    - 定义动作类型
    - _Requirements: 12.1, 12.2, 12.3, 12.4_
  
  - [ ] 20.2 实现 LumoraAutomationViewModel
    - 实现规则列表管理
    - 实现规则创建逻辑
    - 实现规则启用/禁用逻辑
    - 实现触发器监听和动作执行
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5, 12.6, 12.7_
  
  - [ ] 20.3 实现 LumoraAutomationScreen
    - 实现规则列表 UI
    - 实现规则创建 UI
    - 实现触发器和动作配置 UI
    - _Requirements: 12.1, 12.2, 12.3, 12.4, 12.5, 12.6, 12.7_
  
  - [ ]* 20.4 编写自动化属性测试
    - **Property 28: 自动化规则持久化往返一致性**
    - **Property 29: 触发条件满足时执行动作**
    - **Property 30: 自动化规则可启用禁用**
    - **验证需求: 12.5, 12.6, 12.7**

- [ ] 21. Feature 层 - 用户管理模块
  - [ ] 21.1 实现 LumoraAuthViewModel
    - 实现登录逻辑
    - 实现令牌存储和验证
    - 实现登出逻辑
    - 实现令牌过期处理
    - _Requirements: 13.1, 13.2, 13.3, 13.4, 13.6_
  
  - [ ] 21.2 实现 LumoraLoginScreen
    - 实现登录表单 UI
    - 实现登录状态反馈
    - 实现导航逻辑
    - _Requirements: 13.1, 13.3, 13.4_
  
  - [ ] 21.3 实现 LumoraProfileScreen
    - 实现用户信息展示
    - 实现用户信息编辑
    - 实现登出功能
    - _Requirements: 13.5, 13.6_
  
  - [ ]* 21.4 编写用户管理属性测试
    - **Property 32: 登出时清除本地数据**
    - **验证需求: 13.6**

- [ ] 22. Checkpoint - 确保 Feature 层测试通过
  - 运行所有 Feature 层单元测试和属性测试
  - 运行 Compose UI 测试
  - 确认所有测试通过，如有问题请询问用户

- [ ] 23. 后端平台集成
  - [ ] 23.1 配置后端连接
    - 配置 MQTT Broker URL
    - 配置 REST API Base URL
    - 实现连接测试功能
    - _Requirements: 14.1, 14.2_
  
  - [ ] 23.2 实现设备类型映射
    - 实现 35+ 种设备类型的映射逻辑
    - 实现设备状态解析器
    - 实现设备控制指令生成器
    - _Requirements: 14.3, 14.4, 14.5, 14.6_
  
  - [ ]* 23.3 编写后端集成属性测试
    - **Property 33: 支持所有后端平台设备类型**
    - **Property 34: 接收并处理后端状态更新**
    - **Property 35: MQTT 主题结构一致性**
    - **验证需求: 14.3, 14.4, 14.5**

- [ ] 24. 错误处理实现
  - [ ] 24.1 实现错误处理器
    - 实现 LumoraErrorHandler
    - 实现 LumoraMqttErrorHandler
    - 实现 LumoraCommandErrorHandler
    - 实现 LumoraPersistenceErrorHandler
    - _Requirements: 18.1, 18.2, 18.3, 18.4_
  
  - [ ] 24.2 实现崩溃报告
    - 集成 Firebase Crashlytics
    - 实现 LumoraCrashReporter
    - 实现敏感信息脱敏
    - _Requirements: 18.5, 18.6_
  
  - [ ]* 24.3 编写错误处理属性测试
    - **Property 46: 网络错误显示友好消息**
    - **Property 47: 指令失败显示具体原因**
    - **Property 48: 错误日志记录**
    - **验证需求: 18.1, 18.2, 18.4**

- [ ] 25. 离线功能实现
  - [ ] 25.1 实现离线检测
    - 实现网络状态监听
    - 实现离线模式切换
    - 实现离线指示器 UI
    - _Requirements: 15.4, 16.3_
  
  - [ ] 25.2 实现指令队列
    - 实现离线指令队列
    - 实现网络恢复后指令同步
    - _Requirements: 15.5, 15.6_
  
  - [ ]* 25.3 编写离线功能属性测试
    - **Property 39: 离线时指令队列化**
    - **Property 43: 过期缓存视觉指示**
    - **验证需求: 15.5, 16.6**

- [ ] 26. 多设备同步实现
  - [ ] 26.1 实现状态同步逻辑
    - 实现 MQTT 广播监听
    - 实现本地状态更新
    - 实现冲突解决策略
    - _Requirements: 17.1, 17.2, 17.3, 17.4, 17.5_
  
  - [ ]* 26.2 编写状态同步属性测试
    - **Property 44: 状态广播更新本地状态**
    - **Property 45: 多用户状态冲突解决**
    - **验证需求: 17.2, 17.3, 17.4**

- [ ] 27. 性能优化
  - [ ] 27.1 实现性能监控
    - 实现 UI 响应时间监控
    - 实现内存使用监控
    - 实现网络请求性能监控
    - _Requirements: 19.1, 19.2, 19.5_
  
  - [ ] 27.2 实现分页加载
    - 实现设备列表分页
    - 实现懒加载策略
    - _Requirements: 19.4_
  
  - [ ] 27.3 优化后台线程
    - 确保所有网络操作在后台线程
    - 优化数据库查询性能
    - _Requirements: 19.3_
  
  - [ ]* 27.4 编写性能属性测试
    - **Property 49: UI 响应时间限制**
    - **Property 50: 设备列表加载时间限制**
    - **Property 51: 网络操作后台执行**
    - **Property 52: 大列表分页加载**
    - **Property 53: 内存使用限制**
    - **验证需求: 19.1, 19.2, 19.3, 19.4, 19.5**

- [ ] 28. UI/UX 完善
  - [ ] 28.1 实现主题系统
    - 实现 Material Design 3 主题
    - 实现明暗主题切换
    - 实现主题持久化
    - _Requirements: 20.1, 20.2, 20.3_
  
  - [ ] 28.2 实现触觉反馈
    - 为重要操作添加触觉反馈
    - _Requirements: 20.4_
  
  - [ ] 28.3 实现无障碍支持
    - 确保所有交互元素满足最小触摸目标（48dp）
    - 添加内容描述（contentDescription）
    - 测试 TalkBack 兼容性
    - 支持大字体
    - _Requirements: 20.6, 20.7_
  
  - [ ]* 28.4 编写 UI/UX 属性测试
    - **Property 54: 重要操作触发触觉反馈**
    - **Property 55: 交互元素最小触摸目标**
    - **验证需求: 20.4, 20.6**

- [ ] 29. App 模块组装
  - [ ] 29.1 实现导航系统
    - 配置 Jetpack Navigation
    - 定义导航图
    - 实现深度链接
    - _Requirements: 9.5, 11.5_
  
  - [ ] 29.2 实现主 Activity
    - 实现 LumoraMainActivity
    - 配置 Hilt 依赖注入
    - 实现启动逻辑
    - _Requirements: 1.1, 1.2, 1.3_
  
  - [ ] 29.3 配置应用清单
    - 配置权限（网络、存储）
    - 配置 MQTT Service
    - 配置应用图标和主题
    - _Requirements: 1.1, 1.6_

- [ ] 30. 集成测试
  - [ ]* 30.1 编写端到端测试
    - 测试完整用户流程：登录 → 查看设备 → 控制设备
    - 测试添加设备流程
    - 测试自动化规则流程
    - 测试离线场景
    - _Requirements: 所有功能需求_
  
  - [ ]* 30.2 编写 MQTT 集成测试
    - 使用嵌入式 MQTT Broker 测试
    - 测试消息发送和接收
    - 测试连接和重连
    - _Requirements: 4.1, 4.2, 4.5_

- [ ] 31. Final Checkpoint - 完整测试验证
  - 运行所有单元测试、属性测试、集成测试
  - 生成测试覆盖率报告（目标 80%）
  - 运行静态代码分析（Detekt, Lint）
  - 手动测试关键用户流程
  - 确认所有测试通过，如有问题请询问用户

## Notes

- 标记 `*` 的任务为可选任务，可以跳过以加快 MVP 开发
- 每个任务都引用了具体的需求编号，确保需求追溯性
- 属性测试最少运行 100 次迭代
- 单元测试和属性测试互补，共同确保代码质量
- Checkpoint 任务用于阶段性验证，确保增量开发的正确性
