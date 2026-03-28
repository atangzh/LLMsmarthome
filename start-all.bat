@echo off
chcp 65001 >nul
title 智能家居系统启动脚本

echo ========================================
echo 智能家居系统启动脚本
echo ========================================
echo.

echo [1/7] 启动 EMQX MQTT Broker...
cd /d F:\emqx5.3.2\bin
start "EMQX MQTT Broker" cmd /k "emqx.cmd start"
echo EMQX 启动命令已发送
echo.

timeout /t 5 /nobreak >nul

echo [2/7] 启动 Redis 服务...
cd /d E:\Redis\Redis-x64-3.2.100
start "Redis" cmd /k "redis-server.exe"
echo Redis 启动命令已发送
echo.

timeout /t 3 /nobreak >nul

echo [3/7] 启动 Ollama AI 服务...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform
start "Ollama AI" cmd /k "ollama serve"
echo Ollama 启动命令已发送
echo.

timeout /t 3 /nobreak >nul

echo [4/7] 启动家电平台后端（Java）...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\simulator
start "家电平台后端（Java）" cmd /k "java -jar target\smart-home-backend-1.0.0.jar"
echo 家电平台后端（Java）启动命令已发送
echo.

timeout /t 8 /nobreak >nul

echo [5/7] 启动控制平台后端...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform
start "控制平台后端" cmd /k "java -jar target\control-platform-1.0.0.jar"
echo 控制平台后端启动命令已发送
echo.

timeout /t 8 /nobreak >nul

echo [6/7] 启动家电平台前端（Portal）...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform\portal
start "家电平台前端（Portal）" cmd /k "npm run dev"
echo 家电平台前端（Portal）启动命令已发送
echo.

timeout /t 3 /nobreak >nul

echo [7/7] 启动控制平台前端...
cd /d G:\SimHomeLLM\Smart-home-appliance-simulation-platform\control-platform-frontend
start "控制平台前端" cmd /k "npm run dev"
echo 控制平台前端启动命令已发送
echo.

echo ========================================
echo 所有服务启动命令已发送！
echo ========================================
echo.
echo 请等待 15-20 秒让所有服务完全启动
echo.
echo 访问地址：
echo   家电平台（Portal）: http://localhost:3001
echo   控制平台前端: http://localhost:3002
echo   控制平台静态界面: http://localhost:8085
echo   EMQX Dashboard: http://localhost:18083
echo   Ollama API: http://localhost:11434
echo   Redis: localhost:6379
echo.
echo 服务端口：
echo   家电平台后端（Java）: 8082
echo   控制平台后端: 8085
echo   家电平台前端（Portal）: 3001
echo   控制平台前端: 3002
echo.
echo 提示：
echo - 所有服务都在独立窗口中运行
echo - 不要关闭这些窗口
echo - 如需停止所有服务，请使用 stop-all.bat
echo.
pause
