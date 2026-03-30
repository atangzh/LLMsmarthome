@echo off
chcp 65001 >nul
title Smart Home System - Stop All Services

echo.
echo ========================================
echo  Smart Home System - Stop All Services
echo ========================================
echo.

echo Stopping all services...
echo.

REM ========================================
REM Stop Frontend Services
REM ========================================
echo [1/7] Stopping Portal Frontend (port 3000)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3000" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
echo   Done
echo.

echo [2/7] Stopping Control Frontend (port 3002)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":3002" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
echo   Done
echo.

REM ========================================
REM Stop Backend Services
REM ========================================
echo [3/7] Stopping Simulator Backend (port 8082)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8082" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
echo   Done
echo.

echo [4/7] Stopping Control Platform Backend (port 8085)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8085" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
echo   Done
echo.

REM ========================================
REM Stop AI and Data Services
REM ========================================
echo [5/7] Stopping Ollama AI Service (port 11434)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":11434" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
echo   Done
echo.

echo [6/7] Stopping Redis (port 6379)...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":6379" ^| findstr "LISTENING"') do (
    taskkill /F /PID %%a 2>nul >nul
)
taskkill /F /IM redis-server.exe 2>nul >nul
echo   Done
echo.

REM ========================================
REM Stop EMQX
REM ========================================
echo [7/7] Stopping EMQX...
if exist "F:\emqx5.3.2\bin\emqx.cmd" (
    cd /d F:\emqx5.3.2\bin
    emqx.cmd stop 2>nul >nul
)
echo   Done
echo.

REM ========================================
REM Cleanup remaining processes
REM ========================================
echo Cleaning up remaining processes...
taskkill /F /IM java.exe 2>nul >nul
taskkill /F /IM javaw.exe 2>nul >nul
taskkill /F /IM node.exe 2>nul >nul
echo   Done
echo.

echo ========================================
echo  All Services Stopped!
echo ========================================
echo.
pause
