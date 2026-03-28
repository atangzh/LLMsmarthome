$ErrorActionPreference = "Stop"

$projectRoot = "g:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform"
$pythonScript = "$projectRoot\main.py"
$portalDir = "$projectRoot\portal"
$simulatorDir = "$projectRoot\simulator"

$logDir = "$projectRoot\logs"
if (-not (Test-Path $logDir)) {
    New-Item -ItemType Directory -Path $logDir | Out-Null
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   智能家电仿真平台 - 一键启动" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$processes = @()

Write-Host "[1/3] 启动 Python 仿真器..." -ForegroundColor Yellow
$pythonLog = "$logDir\python.log"
$pythonProcess = Start-Process -FilePath "python" -ArgumentList $pythonScript -NoNewWindow -RedirectStandardOutput $pythonLog -RedirectStandardError "$logDir\python_error.log" -PassThru
$processes += $pythonProcess
Write-Host "   ✓ Python 仿真器已启动 (PID: $($pythonProcess.Id))" -ForegroundColor Green
Write-Host "   日志: $pythonLog" -ForegroundColor Gray
Write-Host ""

Start-Sleep -Seconds 2

Write-Host "[2/3] 启动 Portal 前端..." -ForegroundColor Yellow
$portalLog = "$logDir\portal.log"
$portalProcess = Start-Process -FilePath "npm" -ArgumentList "run", "dev" -WorkingDirectory $portalDir -NoNewWindow -RedirectStandardOutput $portalLog -RedirectStandardError "$logDir\portal_error.log" -PassThru
$processes += $portalProcess
Write-Host "   ✓ Portal 前端已启动 (PID: $($portalProcess.Id))" -ForegroundColor Green
Write-Host "   日志: $portalLog" -ForegroundColor Gray
Write-Host "   访问地址: http://localhost:3000" -ForegroundColor Cyan
Write-Host ""

Start-Sleep -Seconds 3

Write-Host "[3/3] 启动 Simulator 后端..." -ForegroundColor Yellow
$simulatorLog = "$logDir\simulator.log"
$simulatorProcess = Start-Process -FilePath "mvn" -ArgumentList "spring-boot:run" -WorkingDirectory $simulatorDir -NoNewWindow -RedirectStandardOutput $simulatorLog -RedirectStandardError "$logDir\simulator_error.log" -PassThru
$processes += $simulatorProcess
Write-Host "   ✓ Simulator 后端已启动 (PID: $($simulatorProcess.Id))" -ForegroundColor Green
Write-Host "   日志: $simulatorLog" -ForegroundColor Gray
Write-Host "   API 地址: http://localhost:8080" -ForegroundColor Cyan
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   所有服务已启动！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "进程信息:" -ForegroundColor White
Write-Host "  Python 仿真器: PID $($pythonProcess.Id)" -ForegroundColor Gray
Write-Host "  Portal 前端:   PID $($portalProcess.Id)" -ForegroundColor Gray
Write-Host "  Simulator 后端: PID $($simulatorProcess.Id)" -ForegroundColor Gray
Write-Host ""
Write-Host "查看日志:" -ForegroundColor White
Write-Host "  Python:   Get-Content $pythonLog -Wait" -ForegroundColor Gray
Write-Host "  Portal:   Get-Content $portalLog -Wait" -ForegroundColor Gray
Write-Host "  Simulator: Get-Content $simulatorLog -Wait" -ForegroundColor Gray
Write-Host ""
Write-Host "停止所有服务: .\stop.ps1" -ForegroundColor Yellow
Write-Host ""

$pidFile = "$logDir\pids.txt"
$processes | ForEach-Object { $_.Id } | Out-File -FilePath $pidFile -Encoding UTF8
Write-Host "进程ID已保存到: $pidFile" -ForegroundColor Gray
