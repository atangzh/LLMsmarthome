$ErrorActionPreference = "Stop"

$projectRoot = "g:\SimHomeLLM\Smart-home-appliance-simulation-platform\Smart-home-appliance-simulation-platform"
$pidFile = "$projectRoot\logs\pids.txt"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   智能家电仿真平台 - 停止服务" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$stoppedCount = 0

if (Test-Path $pidFile) {
    $pids = Get-Content $pidFile -ErrorAction SilentlyContinue
    
    if ($pids) {
        Write-Host "正在停止已记录的进程..." -ForegroundColor Yellow
        
        foreach ($pid in $pids) {
            $pid = $pid.Trim()
            if ($pid -match '^\d+$') {
                try {
                    $process = Get-Process -Id $pid -ErrorAction SilentlyContinue
                    if ($process) {
                        Write-Host "  停止进程 PID $pid ($($process.ProcessName))..." -ForegroundColor Gray
                        Stop-Process -Id $pid -Force -ErrorAction SilentlyContinue
                        $stoppedCount++
                        Write-Host "  ✓ 已停止" -ForegroundColor Green
                    }
                } catch {
                    Write-Host "  ✗ 进程 $pid 不存在或已停止" -ForegroundColor Red
                }
            }
        }
        
        Remove-Item $pidFile -Force -ErrorAction SilentlyContinue
        Write-Host ""
    }
}

Write-Host "正在查找并停止其他相关进程..." -ForegroundColor Yellow

$targetProcesses = @("python", "node", "java")
$stoppedExtra = 0

foreach ($procName in $targetProcesses) {
    $processes = Get-Process -Name $procName -ErrorAction SilentlyContinue | Where-Object {
        $_.Path -like "*Smart-home-appliance-simulation-platform*"
    }
    
    foreach ($proc in $processes) {
        try {
            Write-Host "  停止进程 $($proc.ProcessName) (PID: $($proc.Id))..." -ForegroundColor Gray
            Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
            $stoppedExtra++
            Write-Host "  ✓ 已停止" -ForegroundColor Green
        } catch {
            Write-Host "  ✗ 停止失败" -ForegroundColor Red
        }
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   服务停止完成" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "已停止进程数: $($stoppedCount + $stoppedExtra)" -ForegroundColor White
Write-Host ""
