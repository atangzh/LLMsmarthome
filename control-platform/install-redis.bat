@echo off
chcp 65001 >nul
echo ========================================
echo Redis Installation and Start Script
echo ========================================
echo.

set REDIS_DIR=E:\Redis

echo [Step 1/4] Create Redis directory...
if not exist "%REDIS_DIR%" (
    mkdir "%REDIS_DIR%"
    echo OK: Created directory %REDIS_DIR%
) else (
    echo OK: Directory exists %REDIS_DIR%
)
echo.

echo [Step 2/4] Download Redis...
echo.
echo Please follow these steps:
echo.
echo 1. Visit https://github.com/microsoftarchive/redis/releases
echo 2. Download Redis-x64-3.2.100.zip (or newer)
echo 3. Save to: %REDIS_DIR%
echo 4. Extract zip file
echo.
pause

echo.
echo [Step 3/4] Check if Redis is installed...
if not exist "%REDIS_DIR%\redis-server.exe" (
    echo ERROR: Redis not found in %REDIS_DIR%
    echo.
    echo Please ensure:
    echo 1. Downloaded Redis zip file
    echo 2. Extracted to: %REDIS_DIR%
    echo 3. redis-server.exe exists
    pause
    exit /b 1
)

echo OK: Redis is installed
echo.

echo [Step 4/4] Start Redis server...
echo.
echo Starting Redis server in new window...
start "Redis Server" cmd /k "cd /d %REDIS_DIR% && redis-server.exe"

echo Waiting for Redis to start...
timeout /t 3 >nul

echo.
echo Testing Redis connection...
"%REDIS_DIR%\redis-cli.exe" ping
if %errorlevel% neq 0 (
    echo WARNING: Redis may not be ready yet
    echo.
    echo Please check the Redis window for errors
) else (
    echo OK: Redis is running and responding
)

echo.
echo ========================================
echo Installation Complete!
echo ========================================
echo.
echo Redis Info:
echo - Location: %REDIS_DIR%
echo - Port: 6379
echo.
echo Next Steps:
echo 1. Keep Redis window open
echo 2. Start Ollama: E:\Ollama\ollama.exe serve
echo 3. Start simulation: python main.py
echo 4. Start control platform: mvn spring-boot:run
echo 5. Visit: http://localhost:8082
echo.
pause
