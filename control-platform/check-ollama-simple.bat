@echo off
echo ========================================
echo Ollama 安装检查
echo ========================================
echo.

echo [1/4] 检查 Ollama 是否安装...
ollama --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Ollama 未安装
    echo.
    echo 请访问 https://ollama.ai/download 下载安装
    pause
    exit /b 1
)

echo ✅ Ollama 已安装
echo 版本信息：
ollama --version
echo.

echo [2/4] 检查 DeepSeek 模型...
ollama list | findstr /i "deepseek" >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ DeepSeek 模型未下载
    echo.
    echo 正在下载 DeepSeek-R1 1.5B 模型...
    echo 大小: 约 1.5GB，请耐心等待...
    echo.
    ollama pull deepseek-r1:1.5b
    if %errorlevel% neq 0 (
        echo ❌ 模型下载失败
        pause
        exit /b 1
    )
    echo ✅ DeepSeek 模型下载成功
) else (
    echo ✅ DeepSeek 模型已下载
    echo.
    echo 模型列表：
    ollama list
)
echo.

echo [3/4] 检查 Ollama 服务是否运行...
tasklist | findstr /i "ollama.exe" >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  Ollama 服务未运行
    echo.
    echo 正在启动 Ollama 服务...
    start ollama serve
    echo 等待服务启动...
    timeout /t 5 >nul
    echo ✅ Ollama 服务已启动
) else (
    echo ✅ Ollama 服务正在运行
)
echo.

echo [4/4] 测试 Ollama API...
curl -s http://localhost:11434/api/tags >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Ollama API 无法访问
    echo.
    echo 请检查：
    echo 1. Ollama 服务是否正在运行
    echo 2. 防火墙是否阻止了连接
    echo 3. 端口 11434 是否被占用
    pause
    exit /b 1
)
echo ✅ Ollama API 正常
echo.

echo ========================================
echo ✅ 所有检查通过！
echo ========================================
echo.
echo Ollama 已准备就绪，可以启动智能家居系统了！
echo.
pause
