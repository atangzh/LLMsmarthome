@echo off
chcp 65001 >nul
echo ========================================
echo Ollama Installation Script - Install to E Drive
echo ========================================
echo.

set OLLAMA_INSTALL_DIR=E:\Ollama
set OLLAMA_MODELS_DIR=E:\OllamaModels

echo [Step 1/6] Create installation directories...
if not exist "%OLLAMA_INSTALL_DIR%" (
    mkdir "%OLLAMA_INSTALL_DIR%"
    echo OK: Created directory %OLLAMA_INSTALL_DIR%
) else (
    echo OK: Directory exists %OLLAMA_INSTALL_DIR%
)

if not exist "%OLLAMA_MODELS_DIR%" (
    mkdir "%OLLAMA_MODELS_DIR%"
    echo OK: Created directory %OLLAMA_MODELS_DIR%
) else (
    echo OK: Directory exists %OLLAMA_MODELS_DIR%
)
echo.

echo [Step 2/6] Set environment variables...
setx OLLAMA_MODELS "%OLLAMA_MODELS_DIR%"
setx PATH "%PATH%;%OLLAMA_INSTALL_DIR%"
echo OK: Environment variables set
echo.
echo Note: Environment variables will take effect in new PowerShell window
echo.

echo [Step 3/6] Download Ollama...
echo.
echo Please follow these steps:
echo.
echo 1. Visit https://ollama.ai/download
echo 2. Download Windows version (OllamaSetup.exe)
echo 3. Save installer to: %OLLAMA_INSTALL_DIR%
echo 4. Run installer
echo.
echo Tip: Choose custom installation path as %OLLAMA_INSTALL_DIR%
echo.
pause

echo.
echo [Step 4/6] Check if Ollama is installed...
if not exist "%OLLAMA_INSTALL_DIR%\ollama.exe" (
    echo ERROR: Ollama not installed to specified directory
    echo.
    echo Please ensure:
    echo 1. Downloaded and ran OllamaSetup.exe
    echo 2. Installation path is: %OLLAMA_INSTALL_DIR%
    echo 3. Press any key to continue after installation...
    pause
)

echo OK: Ollama is installed
echo.

echo [Step 5/6] Verify installation...
"%OLLAMA_INSTALL_DIR%\ollama.exe" --version
if %errorlevel% neq 0 (
    echo ERROR: Ollama verification failed
    pause
    exit /b 1
)
echo OK: Ollama installation verified
echo.

echo [Step 6/6] Download DeepSeek model...
echo.
echo Downloading DeepSeek-R1 1.5B model...
echo Size: ~1.5GB
echo Location: %OLLAMA_MODELS_DIR%
echo Please wait patiently...
echo.

"%OLLAMA_INSTALL_DIR%\ollama.exe" pull deepseek-r1:1.5b
if %errorlevel% neq 0 (
    echo ERROR: Model download failed
    pause
    exit /b 1
)

echo OK: DeepSeek model downloaded
echo.

echo ========================================
echo Installation Complete!
echo ========================================
echo.
echo Installation Info:
echo - Ollama Location: %OLLAMA_INSTALL_DIR%
echo - Models Location: %OLLAMA_MODELS_DIR%
echo.
echo Next Steps:
echo 1. Close current PowerShell window
echo 2. Open new PowerShell window
echo 3. Run: %OLLAMA_INSTALL_DIR%\ollama.exe serve
echo.
pause
