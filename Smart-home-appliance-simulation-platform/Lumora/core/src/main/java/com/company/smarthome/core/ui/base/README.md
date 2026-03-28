# LumoraBaseActivity 使用指南

## 概述

`LumoraBaseActivity` 是所有 Activity 的基类，提供以下功能：
- 自动错误处理（通过 Snackbar 显示）
- Material Design 3 主题配置
- 统一的 Compose UI 设置
- 加载状态管理

## 使用方法

### 1. 创建 ViewModel

继承 `LumoraBaseViewModel` 并实现业务逻辑：

```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val repository: MyRepository
) : LumoraBaseViewModel() {
    
    private val _data = MutableStateFlow<List<Item>>(emptyList())
    val data: StateFlow<List<Item>> = _data.asStateFlow()
    
    fun loadData() {
        viewModelScope.launch {
            setLoading(true)
            try {
                val result = repository.getData()
                _data.value = result
            } catch (e: Exception) {
                showError("加载数据失败: ${e.message}")
            } finally {
                setLoading(false)
            }
        }
    }
}
```

### 2. 创建 Activity

继承 `LumoraBaseActivity` 并实现 `Content` 方法：

```kotlin
@AndroidEntryPoint
class MyActivity : LumoraBaseActivity() {
    
    override val viewModel: MyViewModel by viewModels()
    
    @Composable
    override fun Content(snackbarHostState: SnackbarHostState) {
        val data by viewModel.data.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()
        val errorState by viewModel.errorState.collectAsState()
        
        // 显示错误消息
        LaunchedEffect(errorState) {
            errorState?.let {
                snackbarHostState.showSnackbar(it)
            }
        }
        
        // UI 内容
        Column(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                LazyColumn {
                    items(data) { item ->
                        Text(text = item.name)
                    }
                }
            }
        }
    }
}
```

## 功能特性

### 错误处理

ViewModel 中调用 `showError(message)` 会自动在 UI 中显示 Snackbar：

```kotlin
try {
    // 执行操作
} catch (e: Exception) {
    showError("操作失败: ${e.message}")
}
```

### 加载状态

使用 `setLoading(boolean)` 管理加载状态：

```kotlin
fun performAction() {
    viewModelScope.launch {
        setLoading(true)
        try {
            // 执行操作
        } finally {
            setLoading(false)
        }
    }
}
```

### 主题配置

应用自动使用 Material Design 3 主题，支持：
- 明暗主题自动切换
- 动态颜色（Android 12+）
- 系统状态栏颜色适配

## Requirements

- Requirements: 2.4 - Core 层基础 UI 组件
- Requirements: 20.1 - Material Design 3 规范
- Requirements: 20.2 - 明暗主题支持
