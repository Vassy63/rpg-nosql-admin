param()
$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
$EnvFile = Join-Path $ProjectDir ".env"
$AppJar = Join-Path $ProjectDir "target\rpg-nosql-admin-app.jar"

if (-not (Test-Path $AppJar)) {
    Write-Error "Không tìm thấy: $AppJar. Hãy chạy mvn clean package trước."
    exit 1
}

Write-Host "=== Chạy RpgNoSqlAdmin Application (Profile: docker) ===" -ForegroundColor Cyan

# Đọc .env an toàn
if (Test-Path $EnvFile) {
    Write-Host "Đang nạp biến môi trường từ .env..."
    Get-Content $EnvFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -match "^([^#=]+)=(.*)$") {
            $name = $matches[1].Trim()
            $value = $matches[2].Trim()
            [System.Environment]::SetEnvironmentVariable($name, $value, "Process")
        }
    }
} else {
    Write-Host "[WARNING] Không tìm thấy file .env" -ForegroundColor Yellow
}

# Kiểm tra biến bắt buộc
$MongoUser = $env:MONGO_USER
$MongoPass = $env:MONGO_PASSWORD
$MongoDb = $env:MONGO_DB
$MongoUri = $env:MONGODB_URI

if ([string]::IsNullOrWhiteSpace($MongoUser) -or [string]::IsNullOrWhiteSpace($MongoPass) -or [string]::IsNullOrWhiteSpace($MongoDb)) {
    Write-Error "Các biến bắt buộc (MONGO_USER, MONGO_PASSWORD, MONGO_DB) bị thiếu!"
    exit 1
}

# URL-encode password
Add-Type -AssemblyName System.Web
$EncodedPass = [System.Web.HttpUtility]::UrlEncode($MongoPass)

# Đặt lại URI chuẩn xác cho Java
$FinalUri = "mongodb://${MongoUser}:${EncodedPass}@localhost:27018/${MongoDb}?authSource=admin"

# Cập nhật biến môi trường cho tiến trình hiện tại
$env:MONGODB_URI = $FinalUri
$env:MONGODB_DATABASE = $MongoDb

Write-Host "Biến môi trường đã được nạp an toàn (không hiển thị mật khẩu)." -ForegroundColor Green
Write-Host "Khởi động ứng dụng..." -ForegroundColor Green

Push-Location $ProjectDir
try {
    & java -jar "target\rpg-nosql-admin-app.jar" --spring.profiles.active=docker
} finally {
    Pop-Location
}
