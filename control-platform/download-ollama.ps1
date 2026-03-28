# Ollama Auto-Download Script
# PowerShell Version

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Ollama Auto-Download Script" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set download directory
$downloadDir = "E:\Ollama"
$downloadUrl = "https://ollama.ai/download/OllamaSetup.exe"
$installerPath = Join-Path $downloadDir "OllamaSetup.exe"

# Step 1: Check if directory exists
Write-Host "[Step 1/3] Check download directory..." -ForegroundColor Yellow
if (-not (Test-Path $downloadDir)) {
    New-Item -ItemType Directory -Force -Path $downloadDir | Out-Null
    Write-Host "OK: Created directory $downloadDir" -ForegroundColor Green
} else {
    Write-Host "OK: Directory exists $downloadDir" -ForegroundColor Green
}
Write-Host ""

# Step 2: Download Ollama
Write-Host "[Step 2/3] Download Ollama..." -ForegroundColor Yellow
Write-Host "URL: $downloadUrl" -ForegroundColor White
Write-Host "Destination: $installerPath" -ForegroundColor White
Write-Host "Please wait..." -ForegroundColor Yellow
Write-Host ""

try {
    # Use WebClient to download
    $webClient = New-Object System.Net.WebClient
    $webClient.DownloadFile($downloadUrl, $installerPath)
    $webClient.Dispose()
    
    Write-Host "OK: Download completed!" -ForegroundColor Green
    Write-Host ""
    
    # Check file size
    $fileSize = (Get-Item $installerPath).Length / 1MB
    Write-Host "File size: $([math]::Round($fileSize, 2)) MB" -ForegroundColor White
    
} catch {
    Write-Host "ERROR: Download failed" -ForegroundColor Red
    Write-Host "Error message: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please download manually:" -ForegroundColor Yellow
    Write-Host "1. Visit: $downloadUrl" -ForegroundColor White
    Write-Host "2. Save to: $downloadDir" -ForegroundColor White
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""

# Step 3: Install Ollama
Write-Host "[Step 3/3] Install Ollama..." -ForegroundColor Yellow
Write-Host ""
Write-Host "Installer location: $installerPath" -ForegroundColor White
Write-Host ""
Write-Host "Please follow these steps:" -ForegroundColor Yellow
Write-Host "1. Double-click: $installerPath" -ForegroundColor White
Write-Host "2. Choose custom installation" -ForegroundColor White
Write-Host "3. Set installation path to: $downloadDir" -ForegroundColor White
Write-Host "4. Complete installation" -ForegroundColor White
Write-Host ""

# Ask if user wants to open installer
$response = Read-Host "Do you want to open installer now? (Y/N)"
if ($response -eq "Y" -or $response -eq "y") {
    Start-Process $installerPath
    Write-Host "Installer started!" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Download Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "After installation:" -ForegroundColor Yellow
Write-Host "1. Close this PowerShell window" -ForegroundColor White
Write-Host "2. Open new PowerShell window" -ForegroundColor White
Write-Host "3. Run: $downloadDir\ollama.exe --version" -ForegroundColor White
Write-Host ""
Read-Host "Press Enter to exit"
