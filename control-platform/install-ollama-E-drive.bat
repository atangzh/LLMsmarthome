@echo off
echo ========================================
echo Ollama 安装脚本 - 安装到 E 盘
echo ========================================
echo.

set OLLAMA_INSTALL_DIR=E:\Ollama
set OLLAMA_MODELS_DIR=E:\OllamaModels

echo [步骤 1/6] 创建安装目录...
if not exist "%OLLAMA_INSTALL_DIR%" (
    mkdir "%OLLAMA_INSTALL_DIR%"
    echo ✅ 创建目录: %OLLAMA_INSTALL_DIR%
) else (
    echo ✅ 目录已存在: %OLLAMA_INSTALL_DIR%
)

if not exist "%OLLAMA_MODELS_DIR%" (
    mkdir "%OLLAMA_MODELS_DIR%"
    echo ✅ 创建目录: %OLLAMA_MODELS_DIR%
) else (
    echo ✅ 目录已存在: %OLLAMA_MODELS_DIR%
)
echo.

echo [步骤 2/6] 设置环境变量...
setx OLLAMA_MODELS "%OLLAMA_MODELS_DIR%"
setx PATH "%PATH%;%OLLAMA_INSTALL_DIR%"
echo ✅ 环境变量已设置
echo.
echo 注意：环境变量将在新的 PowerShell 窗口中生效
echo.

echo [步骤 3/6] 下载 Ollama...
echo.
echo 请按照以下步骤操作：
echo.
echo 1. 访问 https://ollama.ai/download
echo 2. 下载 Windows 版本 (OllamaSetup.exe)
echo 3. 将安装程序保存到: %OLLAMA_INSTALL_DIR%
echo 4. 运行安装程序
echo.
echo 提示：安装时选择自定义安装路径为 %OLLAMA_INSTALL_DIR%
echo.
pause

echo.
echo [步骤 4/6] 检查 Ollama 是否安装...
if not exist "%OLLAMA_INSTALL_DIR%\ollama.exe" (
    echo ❌ Ollama 未安装到指定目录
    echo.
    echo 请确保：
    echo 1. 已下载并运行 OllamaSetup.exe
    echo 2. 安装路径为: %OLLAMA_INSTALL_DIR%
    echo 3. 安装完成后，按任意键继续...
    pause
)

echo ✅ Ollama 已安装
echo.

echo [步骤 5/6] 验证安装...
"%OLLAMA_INSTALL_DIR%\ollama.exe" --version
if %errorlevel% neq 0 (
    echo ❌ Ollama 验证失败
    pause
    exit /b 1
)
echo ✅ Ollama 安装验证成功
echo.

echo [步骤 6/6] 下载 DeepSeek 模型...
echo.
echo 正在下载 DeepSeek-R1 1.5B 模型...
echo 大小: 约 1.5GB
echo 安装位置: %OLLAMA_MODELS_DIR%
echo 请耐心等待...
echo.

"%OLLAMA_INSTALL_DIR%\ollama.exe" pull deepseek-r1:1.5b
if %errorlevel% neq 0 (
    echo ❌ 模型下载失败
    pause
    exit /b 1
)

echo ✅ DeepSeek 模型下载成功
echo.

echo ========================================
echo ✅ 安装完成！
echo ========================================
echo.
echo 安装信息：
echo - Ollama 位置: %OLLAMA_INSTALL_DIR%
echo - 模型位置: %OLLAMA_MODELS_DIR%
echo.
echo 下一步：
echo 1. 关闭当前 PowerShell 窗口
echo 2. 打开新的 PowerShell 窗口
echo 3. 运行: %OLLAMA_INSTALL_DIR%\ollama.exe serve
echo.
pause
