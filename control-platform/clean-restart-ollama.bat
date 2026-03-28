@echo off
echo ========================================
echo Ollama 完整清理和重启脚本
echo ========================================
echo.

echo [步骤 1/6] 检查 Ollama 进程...
tasklist | findstr /i "ollama.exe" >nul 2>&1
if %errorlevel% neq 0 (
    echo ✅ 没有运行中的 Ollama 进程
    goto :check_files
)

echo ⚠️  发现运行中的 Ollama 进程
echo.
echo 正在停止所有 Ollama 进程...

:: 尝试正常停止
taskkill /IM ollama.exe >nul 2>&1
timeout /t 2 >nul

:: 强制停止
taskkill /F /IM ollama.exe >nul 2>&1
timeout /t 2 >nul

:: 再次检查
tasklist | findstr /i "ollama.exe" >nul 2>&1
if %errorlevel% equ 0 (
    echo ❌ 无法停止 Ollama 进程
    echo.
    echo 请尝试以下方法：
    echo 1. 以管理员身份运行此脚本
    echo 2. 使用任务管理器手动结束进程
    echo 3. 重启电脑
    pause
    exit /b 1
)

echo ✅ Ollama 进程已停止
echo.

:check_files
echo [步骤 2/6] 等待文件释放...
timeout /t 3 >nul

echo [步骤 3/6] 检查 Ollama 目录...
if exist "%USERPROFILE%\.ollama" (
    echo ✅ 找到 Ollama 目录: %USERPROFILE%\.ollama
) else (
    echo ⚠️  未找到 Ollama 目录
)

echo.
echo [步骤 4/6] 清理临时文件...
if exist "%USERPROFILE%\.ollama\logs" (
    echo 清理日志文件...
    del /Q "%USERPROFILE%\.ollama\logs\*.*" >nul 2>&1
)

if exist "%USERPROFILE%\.ollama\models\blobs" (
    echo 清理临时文件...
    for /d %%d in ("%USERPROFILE%\.ollama\models\blobs\*") do (
        rd /s /q "%%d" >nul 2>&1
    )
)

echo ✅ 清理完成
echo.

echo [步骤 5/6] 验证 Ollama 安装...
ollama --version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Ollama 未安装或不在 PATH 中
    pause
    exit /b 1
)

echo ✅ Ollama 已安装
ollama --version
echo.

echo [步骤 6/6] 启动 Ollama 服务...
echo.
echo 正在启动 Ollama...
echo 服务将在新窗口中运行
echo.
start "Ollama Service" cmd /k "ollama serve"

echo 等待服务启动...
timeout /t 5 >nul

echo.
echo 检查服务状态...
curl -s http://localhost:11434/api/tags >nul 2>&1
if %errorlevel% neq 0 (
    echo ⚠️  服务可能还在启动中
    echo 请稍等片刻后手动测试
    echo.
    echo 手动测试命令：
    echo curl http://localhost:11434/api/tags
) else (
    echo ✅ Ollama 服务已成功启动
    echo.
    echo Ollama 服务信息：
    curl -s http://localhost:11434/api/tags
)

echo.
echo ========================================
echo 操作完成
echo ========================================
echo.
echo 提示：
echo 1. 保持 Ollama 窗口打开，不要关闭
echo 2. 如果服务未启动，请检查防火墙设置
echo 3. 如果仍有问题，请尝试重启电脑
echo.
pause
