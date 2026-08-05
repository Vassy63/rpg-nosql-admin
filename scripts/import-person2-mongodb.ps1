param(
    [switch]$Replace
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
$DataDir = Join-Path $ProjectDir "data\mongodb\person2"

Write-Host "=== Import Person 2 MongoDB ===" -ForegroundColor Cyan
Write-Host "Data dir: $DataDir"

if ($Replace) {
    Write-Host "[WARNING] Chế độ REPLACE - dữ liệu cũ sẽ bị xóa (deleteMany)!" -ForegroundColor Yellow
} else {
    Write-Host "Chế độ: Append (chỉ thực hiện nếu collection trống)"
}

$VatPhamJson = Join-Path $DataDir "vatpham.json"
$GdJson = Join-Path $DataDir "giaodichvatpham.json"

if (-not (Test-Path $VatPhamJson)) {
    Write-Error "Không tìm thấy: $VatPhamJson"
    exit 1
}
if (-not (Test-Path $GdJson)) {
    Write-Error "Không tìm thấy: $GdJson"
    exit 1
}

$VatPhamJsonContent = Get-Content $VatPhamJson -Raw | ConvertFrom-Json
$VatPhamJsonCount = $VatPhamJsonContent.Count
$GdJsonContent = Get-Content $GdJson -Raw | ConvertFrom-Json
$GdJsonCount = $GdJsonContent.Count

Write-Host ""
Write-Host "vatpham.json: $VatPhamJsonCount documents"
Write-Host "giaodichvatpham.json: $GdJsonCount documents"

Write-Host ""
Write-Host "Kiểm tra MongoDB container..." -ForegroundColor Yellow
$MaxWait = 60
$Waited = 0
while ($Waited -lt $MaxWait) {
    $Status = docker compose ps --format json 2>$null | ConvertFrom-Json
    $MongoStatus = $Status | Where-Object { $_.Service -eq "mongodb" }
    
    if ($MongoStatus -and $MongoStatus.Health -eq "healthy") {
        Write-Host "MongoDB: HEALTHY" -ForegroundColor Green
        break
    }
    
    Write-Host "Chờ MongoDB healthy... ($Waited/$MaxWait s)"
    Start-Sleep 5
    $Waited += 5
}

if ($Waited -ge $MaxWait) {
    Write-Error "MongoDB không healthy sau ${MaxWait}s."
    exit 1
}

Write-Host ""
Write-Host "Kiểm tra dữ liệu hiện tại..." -ForegroundColor Yellow

$CountB64 = "dmFyIGFkbWluRGI9ZGIuZ2V0U2libGluZ0RCKCdhZG1pbicpOyBhZG1pbkRiLmF1dGgocHJvY2Vzcy5lbnYuTU9OR09fSU5JVERCX1JPT1RfVVNFUk5BTUUsIHByb2Nlc3MuZW52Lk1PTkdPX0lOSVREQl9ST09UX1BBU1NXT1JEKTsgdmFyIGRiTmFtZT1wcm9jZXNzLmVudi5NT05HT19JTklUREJfREFUQUJBU0U7IHZhciBkYkluc3Q9ZGIuZ2V0U2libGluZ0RCKGRiTmFtZSk7IHByaW50KCdDT1VOVF9WUD0nICsgZGJJbnN0LnZhdHBoYW0uY291bnREb2N1bWVudHMoe30pKTsgcHJpbnQoJ0NPVU5UX0dEPScgKyBkYkluc3QuZ2lhb2RpY2h2YXRwaGFtLmNvdW50RG9jdW1lbnRzKHt9KSk7IHZhciB2cDEgPSBkYkluc3QudmF0cGhhbS5maW5kT25lKCk7IHByaW50KCdTQU1QTEVfVlA9JyArICh2cDEgPyBPYmplY3Qua2V5cyh2cDEpLmpvaW4oJywnKSA6ICdudWxsJykpOw=="
$CountOutput = docker compose exec -T mongodb sh -lc "echo $CountB64 | base64 -d | mongosh --quiet" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi kiểm tra dữ liệu hiện tại (Exit code: $LASTEXITCODE)"
    exit 1
}

$ExistingVatPham = 0
$ExistingGd = 0

foreach ($line in $CountOutput) {
    if ($line -match "COUNT_VP=(\d+)$") { $ExistingVatPham = [int]$matches[1] }
    if ($line -match "COUNT_GD=(\d+)$") { $ExistingGd = [int]$matches[1] }
    if ($line -match "SAMPLE_VP=(.+)$") {
        Write-Host "Sample fields vatpham: $($matches[1])"
    }
}

Write-Host "  vatpham: $ExistingVatPham documents"
Write-Host "  giaodichvatpham: $ExistingGd documents"

if (($ExistingVatPham -gt 0 -or $ExistingGd -gt 0) -and -not $Replace) {
    Write-Error "Collection đã có dữ liệu. Phải dùng cờ -Replace để tiếp tục."
    exit 1
}

if ($Replace -and ($ExistingVatPham -gt 0 -or $ExistingGd -gt 0)) {
    Write-Host ""
    Write-Host "Xóa dữ liệu cũ (deleteMany)..." -ForegroundColor Yellow
    $DeleteB64 = "dmFyIGFkbWluRGI9ZGIuZ2V0U2libGluZ0RCKCdhZG1pbicpOyBhZG1pbkRiLmF1dGgocHJvY2Vzcy5lbnYuTU9OR09fSU5JVERCX1JPT1RfVVNFUk5BTUUsIHByb2Nlc3MuZW52Lk1PTkdPX0lOSVREQl9ST09UX1BBU1NXT1JEKTsgdmFyIGRiTmFtZT1wcm9jZXNzLmVudi5NT05HT19JTklUREJfREFUQUJBU0U7IHZhciBkYkluc3Q9ZGIuZ2V0U2libGluZ0RCKGRiTmFtZSk7IGRiSW5zdC52YXRwaGFtLmRlbGV0ZU1hbnkoe30pOyBkYkluc3QuZ2lhb2RpY2h2YXRwaGFtLmRlbGV0ZU1hbnkoe30pOyBwcmludCgnRGVsZXRlZCBvbGQgZGF0YS4nKTs="
    $DeleteOutput = docker compose exec -T mongodb sh -lc "echo $DeleteB64 | base64 -d | mongosh --quiet" 2>&1
    Write-Host ($DeleteOutput | Out-String)
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Lỗi khi xóa dữ liệu cũ (Exit code: $LASTEXITCODE)"
        exit 1
    }
}

Write-Host ""
Write-Host "Import vatpham..." -ForegroundColor Yellow
$ImportVatPhamOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection vatpham --file /imports/person2/vatpham.json --jsonArray" 2>&1
Write-Host ($ImportVatPhamOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import vatpham thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

Write-Host ""
Write-Host "Import giaodichvatpham..." -ForegroundColor Yellow
$ImportGdOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection giaodichvatpham --file /imports/person2/giaodichvatpham.json --jsonArray" 2>&1
Write-Host ($ImportGdOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import giaodichvatpham thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

Write-Host ""
Write-Host "=== Kiểm tra sau import ===" -ForegroundColor Cyan
$CheckB64 = "dmFyIGFkbWluRGI9ZGIuZ2V0U2libGluZ0RCKCdhZG1pbicpOyBhZG1pbkRiLmF1dGgocHJvY2Vzcy5lbnYuTU9OR09fSU5JVERCX1JPT1RfVVNFUk5BTUUsIHByb2Nlc3MuZW52Lk1PTkdPX0lOSVREQl9ST09UX1BBU1NXT1JEKTsgdmFyIGRiTmFtZT1wcm9jZXNzLmVudi5NT05HT19JTklUREJfREFUQUJBU0U7IHZhciBkYkluc3Q9ZGIuZ2V0U2libGluZ0RCKGRiTmFtZSk7IHByaW50KCdGSU5BTF9WUD0nICsgZGJJbnN0LnZhdHBoYW0uY291bnREb2N1bWVudHMoe30pKTsgcHJpbnQoJ0ZJTkFMX0dEPScgKyBkYkluc3QuZ2lhb2RpY2h2YXRwaGFtLmNvdW50RG9jdW1lbnRzKHt9KSk7IHZhciBpbmRleGVzID0gZGJJbnN0LnZhdHBoYW0uZ2V0SW5kZXhlcygpOyBwcmludCgnSU5ERVhFU19WUD0nICsgaW5kZXhlcy5tYXAoaSA9PiBpLm5hbWUpLmpvaW4oJywgJykpOyB2YXIgZ2RJbmRleGVzID0gZGJJbnN0LmdpYW9kaWNodmF0cGhhbS5nZXRJbmRleGVzKCk7IHByaW50KCdJTkRFWEVTX0dEPScgKyBnZEluZGV4ZXMubWFwKGkgPT4gaS5uYW1lKS5qb2luKCcsICcpKTs="
$CheckOutput = docker compose exec -T mongodb sh -lc "echo $CheckB64 | base64 -d | mongosh --quiet" 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi kiểm tra dữ liệu sau import (Exit code: $LASTEXITCODE)"
    exit 1
}

$FinalVatPham = 0
$FinalGd = 0

foreach ($line in $CheckOutput) {
    if ($line -match "FINAL_VP=(\d+)$") { $FinalVatPham = [int]$matches[1] }
    if ($line -match "FINAL_GD=(\d+)$") { $FinalGd = [int]$matches[1] }
    if ($line -match "INDEXES_VP=(.+)$") { Write-Host "Indexes vatpham: $($matches[1])" }
    if ($line -match "INDEXES_GD=(.+)$") { Write-Host "Indexes giaodichvatpham: $($matches[1])" }
}

Write-Host ""
Write-Host "| Collection           | JSON | MongoDB |"
Write-Host "|----------------------|------|---------|"
Write-Host "| vatpham              | $VatPhamJsonCount    | $FinalVatPham       |"
Write-Host "| giaodichvatpham      | $GdJsonCount    | $FinalGd       |"

if ($FinalVatPham -ne $VatPhamJsonCount -or $FinalGd -ne $GdJsonCount) {
    Write-Error "Số lượng document sau import không khớp!"
    exit 1
}

Write-Host ""
Write-Host "=== Import hoàn thành ===" -ForegroundColor Green
exit 0
