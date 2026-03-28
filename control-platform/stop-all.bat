@echo off
chcp 65001 >nul
title 智能家居系统 - 停止脚本

echo ========================================
echo 智能家居系统 - 停止脚本
echo ========================================
echo.

echo 正在停止所有服务...
echo.

echo [1/5] 停止家电平台前端（Portal）...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3001" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
taskkill /F /IM node.exe 2>nul
echo 家电平台前端（Portal）已停止
echo.

echo [2/5] 停止控制平台前端...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3002" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
taskkill /F /IM node.exe 2>nul
echo 控制平台前端已停止
echo.

timeout /t 2 /nobreak >nul

echo [3/5] 停止家电平台后端（Java）...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8082" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
echo 家电平台后端（Java）已停止
echo.

echo [4/5] 停止控制平台后端...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8085" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
echo 控制平台后端已停止
echo.

timeout /t 2 /nobreak >nul

echo [5/5] 停止 Ollama AI 服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":11434" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
echo Ollama AI 服务已停止
echo.

timeout /t 2 /nobreak >nul

echo [6/6] 停止 Redis 服务...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":6379" ^| findstr "LISTENING"') do taskkill /F /PID %%a 2>nul
taskkill /F /IM redis-server.exe 2>nul
echo Redis 服务已停止
echo.

echo ========================================
echo 所有服务已停止！
echo ========================================
echo.
pause
