@echo off
chcp 65001 >nul
title 智能家居系统 - 一键启动脚本

echo ========================================
echo 智能家居系统 - 一键启动脚本
echo ========================================
echo.

echo [1/5] 启动 Ollama 服务...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform
start "Ollama" cmd /k "ollama serve"
timeout /t 5 >nul
echo ✅ Ollama 已启动
echo.

echo [2/5] 启动 Redis 服务...
cd /d E:\Redis\Redis-x64-3.2.100
start "Redis" cmd /k "redis-server.exe"
timeout /t 3 >nul
echo ✅ Redis 已启动
echo.

echo [3/5] 启动 EMQX 服务...
echo 请确保 EMQX 已安装并启动
echo 访问 http://localhost:18083 检查状态
echo.

echo [4/5] 启动家电平台后端（Java）...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\simulator
start "家电平台后端（Java）" cmd /k "java -jar target\smart-home-backend-1.0.0.jar"
timeout /t 8 >nul
echo ✅ 家电平台后端（Java）已启动
echo.

echo [5/5] 启动控制平台后端...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform
start "控制平台后端" cmd /k "java -jar target\control-platform-1.0.0.jar"
timeout /t 10 >nul
echo ✅ 控制平台后端已启动
echo.

echo ========================================
echo ✅ 所有服务已启动！
echo ========================================
echo.
echo 访问地址：
echo - 控制平台静态界面: http://localhost:8085
echo - 家电平台（Portal）: http://localhost:3001
echo - EMQX 控制台: http://localhost:18083
echo.
echo 服务端口：
echo - 家电平台后端（Java）: 8082
echo - 控制平台后端: 8085
echo - 家电平台前端（Portal）: 3001
echo.
echo 提示：
echo - 所有服务都在独立窗口中运行
echo - 不要关闭这些窗口
echo - 如需停止，请关闭各个窗口或使用 stop-all.bat
echo.
pause
