@echo off
chcp 65001 >nul
echo ========================================
echo    智能家电仿真平台 - 停止服务
echo ========================================
echo.

echo 正在停止相关进程...
echo.

taskkill /FI "WINDOWTITLE eq Python仿真器*" /T /F 2>nul
taskkill /FI "WINDOWTITLE eq Portal前端*" /T /F 2>nul
taskkill /FI "WINDOWTITLE eq Simulator后端*" /T /F 2>nul

echo.
echo 正在查找并停止其他相关进程...
echo.

for /f "tokens=2" %%i in ('tasklist ^| findstr /i "python.exe" ^| findstr /i "Smart-home"') do (
    taskkill /PID %%i /F 2>nul
    echo    已停止 Python 进程 %%i
)

for /f "tokens=2" %%i in ('tasklist ^| findstr /i "node.exe" ^| findstr /i "Smart-home"') do (
    taskkill /PID %%i /F 2>nul
    echo    已停止 Node 进程 %%i
)

for /f "tokens=2" %%i in ('tasklist ^| findstr /i "java.exe" ^| findstr /i "Smart-home"') do (
    taskkill /PID %%i /F 2>nul
    echo    已停止 Java 进程 %%i
)

echo.
echo ========================================
echo    服务停止完成
echo ========================================
echo.

pause
