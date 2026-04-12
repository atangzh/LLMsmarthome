@echo off
echo ========================================
echo Ollama 服务重启脚本
echo ========================================
echo.

echo [步骤 1/3] 检查 Ollama 进程...
tasklist | findstr /i "ollama.exe" >nul 2>&1
if %errorlevel% neq 0 (
    echo ✅ 没有运行中的 Ollama 进程
    goto :start_service
)

echo ⚠️  发现运行中的 Ollama 进程
echo.
echo 正在停止 Ollama 进程...
taskkill /F /IM ollama.exe >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ 停止进程失败
    echo.
    echo 请尝试手动停止：
    echo 1. 打开任务管理器 (Ctrl+Shift+Esc)
    echo 2. 找到 ollama.exe
    echo 3. 右键 → 结束任务
    pause
    exit /b 1
)
echo ✅ Ollama 进程已停止
echo.

:start_service
echo [步骤 2/3] 等待进程完全关闭...
timeout /t 2 >nul
echo.

echo [步骤 3/3] 启动 Ollama 服务...
echo.
echo 正在启动 Ollama...
echo 服务将在新窗口中运行
echo.
start "Ollama Service" cmd /k "ollama serve"

echo 等待服务启动...
timeout /t 3 >nul

echo.
echo 检查服务状态...
curl -s http://localhost:11434/api/tags >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  服务可能还在启动中
    echo 请稍等片刻后手动测试
) else (
    echo ✅ Ollama 服务已成功启动
)

echo.
echo ========================================
echo Ollama 服务信息：
curl -s http://localhost:11434/api/tags
echo ========================================
echo.
echo 提示：保持 Ollama 窗口打开，不要关闭
echo.
pause
