@echo off
chcp 65001 >nul
echo ========================================
echo    智能家电仿真平台 - 一键启动
echo ========================================
echo.

echo [1/3] 启动 Python 仿真器...
start "Python仿真器" cmd /k "cd /d g:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform && python main.py"
echo    ✓ Python 仿真器已启动
echo.

timeout /t 2 /nobreak >nul

echo [2/3] 启动 Portal 前端...
start "Portal前端" cmd /k "cd /d g:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\portal && npm run dev"
echo    ✓ Portal 前端已启动
echo    访问地址: http://localhost:3000
echo.

timeout /t 3 /nobreak >nul

echo [3/3] 启动 Simulator 后端...
start "Simulator后端" cmd /k "cd /d g:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\simulator && mvn spring-boot:run"
echo    ✓ Simulator 后端已启动
echo    API 地址: http://localhost:8080
echo.

echo ========================================
echo    所有服务已启动！
echo ========================================
echo.
echo 提示：关闭对应的命令行窗口即可停止服务
echo       或运行 stop.bat 停止所有服务
echo.

pause
