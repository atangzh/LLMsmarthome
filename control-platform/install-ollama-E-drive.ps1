# Ollama 安装脚本 - 安装到 E 盘
# PowerShell 版本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Ollama 安装脚本 - 安装到 E 盘" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 设置安装路径
$ollamaInstallDir = "E:\Ollama"
$ollamaModelsDir = "E:\OllamaModels"

# 步骤 1: 创建目录
Write-Host "[步骤 1/6] 创建安装目录..." -ForegroundColor Yellow
if (-not (Test-Path $ollamaInstallDir)) {
    New-Item -ItemType Directory -Force -Path $ollamaInstallDir | Out-Null
    Write-Host "✅ 创建目录: $ollamaInstallDir" -ForegroundColor Green
} else {
    Write-Host "✅ 目录已存在: $ollamaInstallDir" -ForegroundColor Green
}

if (-not (Test-Path $ollamaModelsDir)) {
    New-Item -ItemType Directory -Force -Path $ollamaModelsDir | Out-Null
    Write-Host "✅ 创建目录: $ollamaModelsDir" -ForegroundColor Green
} else {
    Write-Host "✅ 目录已存在: $ollamaModelsDir" -ForegroundColor Green
}
Write-Host ""

# 步骤 2: 设置环境变量
Write-Host "[步骤 2/6] 设置环境变量..." -ForegroundColor Yellow
[Environment]::SetEnvironmentVariable("OLLAMA_MODELS", $ollamaModelsDir, "User")
Write-Host "✅ OLLAMA_MODELS = $ollamaModelsDir" -ForegroundColor Green

$currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($currentPath -notlike "*$ollamaInstallDir*") {
    [Environment]::SetEnvironmentVariable("Path", "$currentPath;$ollamaInstallDir", "User")
    Write-Host "✅ PATH 已更新" -ForegroundColor Green
} else {
    Write-Host "✅ PATH 已包含 Ollama" -ForegroundColor Green
}
Write-Host ""

# 步骤 3: 检查 Ollama 是否已安装
Write-Host "[步骤 3/6] 检查 Ollama 安装..." -ForegroundColor Yellow
$ollamaExe = Join-Path $ollamaInstallDir "ollama.exe"

if (-not (Test-Path $ollamaExe)) {
    Write-Host "❌ Ollama 未安装到 $ollamaInstallDir" -ForegroundColor Red
    Write-Host ""
    Write-Host "请按照以下步骤安装：" -ForegroundColor Yellow
    Write-Host "1. 访问 https://ollama.ai/download" -ForegroundColor White
    Write-Host "2. 下载 Windows 版本 (OllamaSetup.exe)" -ForegroundColor White
    Write-Host "3. 将安装程序保存到: $ollamaInstallDir" -ForegroundColor White
    Write-Host "4. 运行安装程序，选择自定义安装路径" -ForegroundColor White
    Write-Host ""
    Read-Host "安装完成后，按 Enter 继续"
}

Write-Host "✅ Ollama 已安装" -ForegroundColor Green
Write-Host ""

# 步骤 4: 验证安装
Write-Host "[步骤 4/6] 验证安装..." -ForegroundColor Yellow
& $ollamaExe --version
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ Ollama 验证失败" -ForegroundColor Red
    Read-Host "按 Enter 退出"
    exit 1
}
Write-Host "✅ Ollama 安装验证成功" -ForegroundColor Green
Write-Host ""

# 步骤 5: 下载 DeepSeek 模型
Write-Host "[步骤 5/6] 下载 DeepSeek 模型..." -ForegroundColor Yellow
Write-Host "模型: deepseek-r1:1.5b" -ForegroundColor White
Write-Host "大小: 约 1.5GB" -ForegroundColor White
Write-Host "位置: $ollamaModelsDir" -ForegroundColor White
Write-Host "请耐心等待..." -ForegroundColor Yellow
Write-Host ""

& $ollamaExe pull deepseek-r1:1.5b
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ 模型下载失败" -ForegroundColor Red
    Write-Host ""
    Write-Host "可能的原因：" -ForegroundColor Yellow
    Write-Host "1. 网络连接问题" -ForegroundColor White
    Write-Host "2. 磁盘空间不足" -ForegroundColor White
    Write-Host "3. E 盘权限问题" -ForegroundColor White
    Read-Host "按 Enter 退出"
    exit 1
}

Write-Host "✅ DeepSeek 模型下载成功" -ForegroundColor Green
Write-Host ""

# 步骤 6: 显示模型列表
Write-Host "[步骤 6/6] 显示已安装的模型..." -ForegroundColor Yellow
& $ollamaExe list
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "✅ 安装完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "安装信息：" -ForegroundColor White
Write-Host "- Ollama 位置: $ollamaInstallDir" -ForegroundColor White
Write-Host "- 模型位置: $ollamaModelsDir" -ForegroundColor White
Write-Host ""
Write-Host "下一步：" -ForegroundColor Yellow
Write-Host "1. 关闭当前 PowerShell 窗口" -ForegroundColor White
Write-Host "2. 打开新的 PowerShell 窗口" -ForegroundColor White
Write-Host "3. 运行: $ollamaExe serve" -ForegroundColor White
Write-Host ""
Read-Host "按 Enter 退出"
