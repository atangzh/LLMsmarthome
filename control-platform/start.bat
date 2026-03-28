@echo off
echo ========================================
echo 智能家居语音控制系统 - 启动脚本
echo ========================================
echo.

echo [1/4] 检查 Java 环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到 Java，请先安装 Java 17 或更高版本
    pause
    exit /b 1
)
echo Java 环境正常
echo.

echo [2/4] 检查 Redis 连接...
redis-cli ping >nul 2>&1
if %errorlevel% neq 0 (
    echo 警告: Redis 未运行，请先启动 Redis
    echo 启动命令: redis-server
    pause
    exit /b 1
)
echo Redis 连接正常
echo.

echo [3/4] 检查 EMQX 连接...
curl -s http://localhost:18083 >nul 2>&1
if %errorlevel% neq 0 (
    echo 警告: EMQX 未运行，请先启动 EMQX
    pause
    exit /b 1
)
echo EMQX 连接正常
echo.

echo [4/4] 检查 Ollama 连接...
curl -s http://localhost:11434/api/tags >nul 2>&1
if %errorlevel% neq 0 (
    echo 警告: Ollama 未运行，请先启动 Ollama
    echo 启动命令: ollama serve
    pause
    exit /b 1
)
echo Ollama 连接正常
echo.

echo 所有依赖服务检查通过！
echo.
echo 正在启动智能家居语音控制系统...
echo.

cd /d "%~dp0"
mvn spring-boot:run

echo.
echo ========================================
echo ✅ 控制平台启动成功！
echo ========================================
echo.
echo 访问地址：http://localhost:8085
echo.
pause
