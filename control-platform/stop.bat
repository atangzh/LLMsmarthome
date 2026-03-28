@echo off
echo ========================================
echo 智能家居语音控制系统 - 停止脚本
echo ========================================
echo.

echo 正在查找 Java 进程...
for /f "tokens=2" %%i in ('tasklist ^| findstr /i "java.exe"') do (
    echo 终止进程 PID: %%i
    taskkill /F /PID %%i >nul 2>&1
)

echo.
echo 智能家居语音控制系统已停止
pause
