@echo off
chcp 65001 >nul
title Smart Home System - One Click Start

REM ========================================
REM Smart Home System Startup Script
REM ========================================

set "BASE_DIR=G:\SimHomeLLM\Smart-home-appliance-simulation-platform"
cd /d "%BASE_DIR%"

echo.
echo ========================================
echo  Smart Home System Startup
echo ========================================
echo.

REM ========================================
REM Step 0: Stop existing processes
REM ========================================
echo [Step 0/7] Stopping existing Java processes...
taskkill /F /IM java.exe 2>nul >nul
taskkill /F /IM javaw.exe 2>nul >nul
timeout /t 2 /nobreak >nul

REM Clean up database lock files
if exist "%BASE_DIR%\Smart-home-appliance-simulation-platform\simulator\data\*.lock" (
    del /F "%BASE_DIR%\Smart-home-appliance-simulation-platform\simulator\data\*.lock" 2>nul >nul
)
if exist "%BASE_DIR%\control-platform\data\*.lock" (
    del /F "%BASE_DIR%\control-platform\data\*.lock" 2>nul >nul
)
echo   Done
echo.

REM ========================================
REM Step 1: Start EMQX MQTT Broker
REM ========================================
echo [Step 1/7] Starting EMQX MQTT Broker...
if not exist "F:\emqx5.3.2\bin\emqx.cmd" (
    echo   ERROR: EMQX not found at F:\emqx5.3.2\bin\emqx.cmd
    goto error_exit
)

cd /d F:\emqx5.3.2\bin
start "EMQX MQTT Broker" cmd /k "emqx.cmd start"
echo   EMQX started, waiting for ready...

REM Wait for EMQX to be ready (check port 1883)
cd /d "%BASE_DIR%"
set EMQX_RETRY=0
:emqx_wait
set /a EMQX_RETRY+=1
timeout /t 2 /nobreak >nul
powershell -Command "$client = New-Object System.Net.Sockets.TcpClient; try { $client.Connect('localhost', 1883); $client.Close(); exit 0 } catch { exit 1 }" >nul 2>&1
if %ERRORLEVEL%==0 (
    echo   EMQX is ready on port 1883
    goto emqx_ok
)
if %EMQX_RETRY% LSS 20 goto emqx_wait
echo   WARNING: EMQX may not be fully ready, continuing...
:emqx_ok
echo.

REM ========================================
REM Step 2: Start Redis
REM ========================================
echo [Step 2/7] Starting Redis...
if not exist "E:\Redis\Redis-x64-3.2.100\redis-server.exe" (
    echo   ERROR: Redis not found at E:\Redis\Redis-x64-3.2.100\redis-server.exe
    goto error_exit
)
cd /d E:\Redis\Redis-x64-3.2.100
start "Redis Server" cmd /k "redis-server.exe"
echo   Redis started
echo.

timeout /t 3 /nobreak >nul

REM ========================================
REM Step 3: Start Ollama AI
REM ========================================
echo [Step 3/7] Starting Ollama AI Service...
cd /d "%BASE_DIR%"
start "Ollama AI" cmd /k "ollama serve"
echo   Ollama started
echo.

timeout /t 3 /nobreak >nul

REM ========================================
REM Step 4: Build and Start Simulator
REM ========================================
echo [Step 4/7] Building and starting Simulator Backend...
cd /d "%BASE_DIR%\Smart-home-appliance-simulation-platform\simulator"
if not exist "pom.xml" (
    echo   ERROR: pom.xml not found in simulator directory
    goto error_exit
)

echo   Building with Maven (this may take a while)...
call mvn clean package -DskipTests -q
if errorlevel 1 (
    echo   ERROR: Maven build failed for simulator
    goto error_exit
)

if not exist "target\smart-home-backend-1.0.0.jar" (
    echo   ERROR: Build artifact not found
    goto error_exit
)

start "Simulator Backend" cmd /k "java -jar target\smart-home-backend-1.0.0.jar"
echo   Simulator started
echo.

timeout /t 8 /nobreak >nul

REM ========================================
REM Step 5: Build and Start Control Platform
REM ========================================
echo [Step 5/7] Building and starting Control Platform Backend...
cd /d "%BASE_DIR%\control-platform"
if not exist "pom.xml" (
    echo   ERROR: pom.xml not found in control-platform directory
    goto error_exit
)

echo   Building with Maven (this may take a while)...
call mvn clean package -DskipTests -q
if errorlevel 1 (
    echo   ERROR: Maven build failed for control platform
    goto error_exit
)

if not exist "target\control-platform-1.0.0.jar" (
    echo   ERROR: Build artifact not found
    goto error_exit
)

start "Control Platform Backend" cmd /k "java -jar target\control-platform-1.0.0.jar"
echo   Control Platform started
echo.

timeout /t 8 /nobreak >nul

REM ========================================
REM Step 6: Start Portal Frontend
REM ========================================
echo [Step 6/7] Starting Portal Frontend...
cd /d "%BASE_DIR%\Smart-home-appliance-simulation-platform\portal"
if not exist "package.json" (
    echo   ERROR: package.json not found in portal directory
    goto error_exit
)
start "Portal Frontend" cmd /k "npm run dev"
echo   Portal started on port 3000
echo.

timeout /t 3 /nobreak >nul

REM ========================================
REM Step 7: Start Control Frontend
REM ========================================
echo [Step 7/7] Starting Control Platform Frontend...
cd /d "%BASE_DIR%\control-platform-frontend"
if not exist "package.json" (
    echo   ERROR: package.json not found in control-platform-frontend directory
    goto error_exit
)
start "Control Frontend" cmd /k "npm run dev"
echo   Control Frontend started
echo.

REM ========================================
REM All services started
REM ========================================
echo.
echo ========================================
echo  All Services Started Successfully!
echo ========================================
echo.
echo Please wait 15-20 seconds for all services to fully initialize
echo.
echo Access URLs:
echo   - Portal Frontend:     http://localhost:3000
echo   - Control Frontend:    http://localhost:3002
echo   - Control Backend:     http://localhost:8085
echo   - Simulator Backend:   http://localhost:8082
echo   - EMQX Dashboard:      http://localhost:18083
echo   - Ollama API:          http://localhost:11434
echo.
echo Note: Do not close the opened command windows
echo       To stop all services, run: stop-all.bat
echo.
goto end

:error_exit
echo.
echo ========================================
echo  Startup Failed!
echo ========================================
echo.
pause
exit /b 1

:end
pause
exit /b 0
