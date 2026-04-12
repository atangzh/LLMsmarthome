# Lumora UI Components

通用 UI 组件库，遵循 Material Design 3 规范，支持明暗主题。

## 组件列表

### LumoraButton
按钮组件，支持三种样式：
- **PRIMARY**: 填充按钮，用于主要操作
- **SECONDARY**: 文本按钮，用于次要操作
- **OUTLINED**: 轮廓按钮，用于中等强调的操作

**使用示例:**
```kotlin
LumoraButton(
    text = "确认",
    onClick = { /* 处理点击 */ },
    type = LumoraButtonType.PRIMARY
)
```

### LumoraTextField
文本输入框组件，支持：
- 标签和占位符
- 错误状态和错误消息
- 前置和后置图标
- 键盘类型和 IME 操作
- 视觉转换（如密码隐藏）

**使用示例:**
```kotlin
LumoraTextField(
    value = text,
    onValueChange = { text = it },
    label = "设备名称",
    placeholder = "请输入设备名称"
)
```

### LumoraCard
卡片容器组件，支持：
- 可点击和不可点击两种模式
- 一致的内边距和圆角
- Material Design 3 高度效果

**使用示例:**
```kotlin
LumoraCard(
    onClick = { /* 处理点击 */ }
) {
    Text("卡片内容")
}
```

### LumoraLoadingIndicator
加载指示器组件，支持三种尺寸：
- **SMALL**: 24dp
- **MEDIUM**: 48dp (默认)
- **LARGE**: 64dp

**使用示例:**
```kotlin
LumoraLoadingIndicator(
    size = LoadingSize.MEDIUM
)
```

### LumoraEmptyState
空状态展示组件，用于显示无内容时的提示：
- 自定义图标
- 提示消息
- 可选的操作按钮

**使用示例:**
```kotlin
LumoraEmptyState(
    message = "暂无设备",
    icon = Icons.Default.DevicesOther,
    actionButton = {
        LumoraButton(
            text = "添加设备",
            onClick = { /* 跳转到添加设备页面 */ }
        )
    }
)
```

### LumoraErrorView
错误视图组件，用于显示错误信息：
- 错误图标
- 错误消息
- 可选的重试按钮

**使用示例:**
```kotlin
LumoraErrorView(
    errorMessage = "网络连接失败",
    onRetry = { /* 重试操作 */ }
)
```

## 主题支持

所有组件都自动支持明暗主题切换，使用 `LumoraTheme` 包裹即可：

```kotlin
LumoraTheme(
    darkTheme = isSystemInDarkTheme()
) {
    // 你的 UI 组件
}
```

## 无障碍支持

所有组件都遵循以下无障碍规范：
- 最小触摸目标 48dp (Requirements: 20.6)
- 支持 TalkBack 屏幕阅读器
- 支持大字体缩放

## Requirements

这些组件满足以下需求：
- **2.4**: Core 层提供基础 UI 组件
- **20.1**: 遵循 Material Design 3 规范
- **20.2**: 支持明暗主题
