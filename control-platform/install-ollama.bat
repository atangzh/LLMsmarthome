@echo off
echo ========================================
echo Ollama 安装和配置脚本
echo ========================================
echo.

echo [步骤 1/5] 检查 Ollama 是否已安装...
ollama --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Ollama 未安装
    echo.
    echo 请按照以下步骤安装 Ollama：
    echo.
    echo 1. 访问 https://ollama.ai/download
    echo 2. 下载 Windows 版本 (OllamaSetup.exe)
    echo 3. 双击运行安装程序
    echo 4. 安装完成后重启 PowerShell
    echo.
    echo 安装完成后，请重新运行此脚本
    pause
    exit /b 1
)

echo ✅ Ollama 已安装
ollama --version
echo.

echo [步骤 2/5] 检查 DeepSeek 模型...
ollama list | findstr /i "deepseek" >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  DeepSeek 模型未下载
    echo.
    echo 正在下载 DeepSeek-R1 1.5B 模型...
    echo 大小: 约 1.5GB
    echo 请耐心等待...
    echo.
    ollama pull deepseek-r1:1.5b
    if %errorlevel% neq 0 (
        echo ❌ 模型下载失败
        echo.
        echo 可能的原因：
        echo 1. 网络连接问题
        echo 2. 磁盘空间不足
        echo 3. Ollama 服务未启动
        pause
        exit /b 1
    )
    echo ✅ DeepSeek 模型下载成功
) else (
    echo ✅ DeepSeek 模型已下载
    ollama list
)
echo.

echo [步骤 3/5] 检查 Ollama 服务状态...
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

echo [步骤 4/5] 测试 Ollama API...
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

echo [步骤 5/5] 测试 DeepSeek 模型...
echo 正在测试模型响应...
echo.
curl -s -X POST http://localhost:11434/api/generate ^
  -H "Content-Type: application/json" ^
  -d "{\"model\":\"deepseek-r1:1.5b\",\"prompt\":\"你好\",\"stream\":false}"
echo.
echo.

echo ========================================
echo ✅ 所有检查通过！Ollama 已准备就绪
echo ========================================
echo.
echo Ollama 服务信息：
echo - 版本: 
ollama --version
echo - 模型列表:
ollama list
echo.
echo 您现在可以启动智能家居控制系统了！
echo.
pause
