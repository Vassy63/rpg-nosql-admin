$ErrorActionPreference = "Stop"

Write-Host "Kiểm tra môi trường Docker cho Testcontainers..."

# 1. Docker CLI và Daemon
try {
    $dockerInfo = docker info --format '{{.OSType}}' 2>&1
} catch {
    Write-Error "Docker daemon chưa sẵn sàng hoặc CLI bị lỗi. Hãy bật Docker Desktop."
    exit 1
}

if ($dockerInfo -notmatch "linux") {
    Write-Error "Docker đang dùng Windows containers thay vì Linux containers. Hãy chuyển sang Linux containers."
    exit 1
}

# 2. Context
$currentContext = docker context show
if ($currentContext -notmatch "desktop-linux" -and $currentContext -notmatch "default") {
    Write-Warning "Docker context hiện tại là $currentContext, không phải desktop-linux hoặc default. Có thể gây lỗi."
}

# 3. Kéo và chạy image mongo:6.0
Write-Host "Kiểm tra image mongo:6.0..."
try {
    docker pull mongo:6.0 | Out-Null
} catch {
    Write-Error "Không thể pull image mongo:6.0. Kiểm tra kết nối mạng."
    exit 1
}

# 4. Kiểm tra biến môi trường
if ($env:DOCKER_HOST -or $env:TESTCONTAINERS_HOST_OVERRIDE) {
    Write-Error "Phát hiện biến DOCKER_HOST hoặc TESTCONTAINERS_HOST_OVERRIDE. Testcontainers có thể bị cấu hình đè. Hãy xóa các biến này."
    exit 1
}

# 5. Kiểm tra ~/.testcontainers.properties
$propFile = Join-Path $env:USERPROFILE ".testcontainers.properties"
if (Test-Path $propFile) {
    Write-Warning "Phát hiện file cấu hình $propFile. Đã tự động xóa để tránh ghi đè lỗi."
    Remove-Item $propFile -Force
}

Write-Host "Môi trường Docker đã sẵn sàng để chạy Testcontainers!"
