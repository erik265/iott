# ============================================================
# IoT Data Collection System - Windows Build Script
# Build backend jar and frontend dist for Ubuntu deployment
# ============================================================
param(
    [switch]$BackendOnly,
    [switch]$FrontendOnly,
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "============================================" -ForegroundColor Green
Write-Host "  IoT Data Collection System - Build" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""

$buildAll = -not ($BackendOnly -or $FrontendOnly)

# === Build Backend ===
if ($buildAll -or $BackendOnly) {
    Write-Host "[1/2] Building backend..." -ForegroundColor Cyan
    Push-Location "$Root\iot-server"

    $mvnArgs = "clean package -DskipTests"
    if ($SkipTests) { $mvnArgs = "clean package -DskipTests" }

    $mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
    if (-not $mvnCmd) {
        Write-Host "Maven not found. Please install Maven and add to PATH." -ForegroundColor Red
        Write-Host "Or use the Maven wrapper: ./mvnw.cmd" -ForegroundColor Yellow
        Pop-Location
        exit 1
    }

    mvn $mvnArgs
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Backend build FAILED!" -ForegroundColor Red
        Pop-Location
        exit 1
    }
    Write-Host "Backend build SUCCESS" -ForegroundColor Green
    $jar = Get-ChildItem -Recurse -Filter "iot-admin-*.jar" | Where-Object { $_.Name -notlike "*sources*" } | Select-Object -First 1
    if ($jar) { Write-Host "  Jar: $($jar.FullName)" -ForegroundColor Gray }
    Pop-Location
}

# === Build Frontend ===
if ($buildAll -or $FrontendOnly) {
    Write-Host "[2/2] Building frontend..." -ForegroundColor Cyan
    Push-Location "$Root\iot-web"

    if (-not (Test-Path node_modules)) {
        Write-Host "Installing npm dependencies..." -ForegroundColor Gray
        npm install
    }
    npm run build
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Frontend build FAILED!" -ForegroundColor Red
        Pop-Location
        exit 1
    }
    Write-Host "Frontend build SUCCESS" -ForegroundColor Green
    Write-Host "  Dist: $Root\iot-web\dist" -ForegroundColor Gray
    Pop-Location
}

Write-Host ""
Write-Host "============================================" -ForegroundColor Green
Write-Host "  Build Complete!" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Green
Write-Host ""
Write-Host "To deploy to Ubuntu 22.04:" -ForegroundColor Yellow
Write-Host "  1. Copy the ENTIRE D:\iott folder to the Ubuntu machine" -ForegroundColor White
Write-Host "  2. On Ubuntu: sudo bash install.sh" -ForegroundColor White
Write-Host ""