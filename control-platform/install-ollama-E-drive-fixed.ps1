# Ollama Installation Script - Install to E Drive
# PowerShell Version - Fixed

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Ollama Installation - E Drive" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set installation paths
$ollamaInstallDir = "E:\Ollama"
$ollamaModelsDir = "E:\OllamaModels"

# Step 1: Create directories
Write-Host "[Step 1/6] Create installation directories..." -ForegroundColor Yellow
if (-not (Test-Path $ollamaInstallDir)) {
    New-Item -ItemType Directory -Force -Path $ollamaInstallDir | Out-Null
    Write-Host "OK: Created directory $ollamaInstallDir" -ForegroundColor Green
} else {
    Write-Host "OK: Directory exists $ollamaInstallDir" -ForegroundColor Green
}

if (-not (Test-Path $ollamaModelsDir)) {
    New-Item -ItemType Directory -Force -Path $ollamaModelsDir | Out-Null
    Write-Host "OK: Created directory $ollamaModelsDir" -ForegroundColor Green
} else {
    Write-Host "OK: Directory exists $ollamaModelsDir" -ForegroundColor Green
}
Write-Host ""

# Step 2: Set environment variables
Write-Host "[Step 2/6] Set environment variables..." -ForegroundColor Yellow
[Environment]::SetEnvironmentVariable("OLLAMA_MODELS", $ollamaModelsDir, "User")
Write-Host "OK: OLLAMA_MODELS = $ollamaModelsDir" -ForegroundColor Green

$currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($currentPath -notlike "*$ollamaInstallDir*") {
    [Environment]::SetEnvironmentVariable("Path", "$currentPath;$ollamaInstallDir", "User")
    Write-Host "OK: PATH updated" -ForegroundColor Green
} else {
    Write-Host "OK: PATH already contains Ollama" -ForegroundColor Green
}
Write-Host ""

# Step 3: Check if Ollama is installed
Write-Host "[Step 3/6] Check Ollama installation..." -ForegroundColor Yellow
$ollamaExe = Join-Path $ollamaInstallDir "ollama.exe"

if (-not (Test-Path $ollamaExe)) {
    Write-Host "ERROR: Ollama not installed to $ollamaInstallDir" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please follow these steps:" -ForegroundColor Yellow
    Write-Host "1. Visit https://ollama.ai/download" -ForegroundColor White
    Write-Host "2. Download Windows version (OllamaSetup.exe)" -ForegroundColor White
    Write-Host "3. Save installer to: $ollamaInstallDir" -ForegroundColor White
    Write-Host "4. Run installer with custom path" -ForegroundColor White
    Write-Host ""
    Read-Host "Press Enter after installation"
}

Write-Host "OK: Ollama is installed" -ForegroundColor Green
Write-Host ""

# Step 4: Verify installation
Write-Host "[Step 4/6] Verify installation..." -ForegroundColor Yellow
& $ollamaExe --version
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Ollama verification failed" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "OK: Ollama installation verified" -ForegroundColor Green
Write-Host ""

# Step 5: Download DeepSeek model
Write-Host "[Step 5/6] Download DeepSeek model..." -ForegroundColor Yellow
Write-Host "Model: deepseek-r1:1.5b" -ForegroundColor White
Write-Host "Size: ~1.5GB" -ForegroundColor White
Write-Host "Location: $ollamaModelsDir" -ForegroundColor White
Write-Host "Please wait..." -ForegroundColor Yellow
Write-Host ""

& $ollamaExe pull deepseek-r1:1.5b
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Model download failed" -ForegroundColor Red
    Write-Host ""
    Write-Host "Possible reasons:" -ForegroundColor Yellow
    Write-Host "1. Network connection issue" -ForegroundColor White
    Write-Host "2. Insufficient disk space" -ForegroundColor White
    Write-Host "3. E drive permission issue" -ForegroundColor White
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "OK: DeepSeek model downloaded" -ForegroundColor Green
Write-Host ""

# Step 6: Show model list
Write-Host "[Step 6/6] Show installed models..." -ForegroundColor Yellow
& $ollamaExe list
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Installation Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Installation Info:" -ForegroundColor White
Write-Host "- Ollama Location: $ollamaInstallDir" -ForegroundColor White
Write-Host "- Models Location: $ollamaModelsDir" -ForegroundColor White
Write-Host ""
Write-Host "Next Steps:" -ForegroundColor Yellow
Write-Host "1. Close current PowerShell window" -ForegroundColor White
Write-Host "2. Open new PowerShell window" -ForegroundColor White
Write-Host "3. Run: $ollamaExe serve" -ForegroundColor White
Write-Host ""
Read-Host "Press Enter to exit"
