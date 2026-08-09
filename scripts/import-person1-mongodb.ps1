param(
    [switch]$Replace
)

$ErrorActionPreference = "Stop"

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
$DataDir = Join-Path $ProjectDir "data\mongodb\person1"

Write-Host "=== Import Person 1 MongoDB ===" -ForegroundColor Cyan
Write-Host "Data dir: $DataDir"

if ($Replace) {
    Write-Host "[WARNING] Chế độ REPLACE - dữ liệu cũ sẽ bị xóa (deleteMany)!" -ForegroundColor Yellow
} else {
    Write-Host "Chế độ: Append (chỉ thực hiện nếu collection trống)"
}

# Khai báo đường dẫn 4 file JSON
$NhanVatJson = Join-Path $DataDir "nhanvat.json"
$TaiKhoanJson = Join-Path $DataDir "taikhoan.json"
$ClassNhanVatJson = Join-Path $DataDir "classnhanvat.json"
$TuDoJson = Join-Path $DataDir "tuido.json"

# Kiểm tra sự tồn tại của các file
if (-not (Test-Path $NhanVatJson)) { Write-Error "Không tìm thấy: $NhanVatJson"; exit 1 }
if (-not (Test-Path $TaiKhoanJson)) { Write-Error "Không tìm thấy: $TaiKhoanJson"; exit 1 }
if (-not (Test-Path $ClassNhanVatJson)) { Write-Error "Không tìm thấy: $ClassNhanVatJson"; exit 1 }
if (-not (Test-Path $TuDoJson)) { Write-Error "Không tìm thấy: $TuDoJson"; exit 1 }

# Đọc số lượng documents trong JSON
$NhanVatJsonCount = (Get-Content $NhanVatJson -Raw | ConvertFrom-Json).Count
$TaiKhoanJsonCount = (Get-Content $TaiKhoanJson -Raw | ConvertFrom-Json).Count
$ClassNhanVatJsonCount = (Get-Content $ClassNhanVatJson -Raw | ConvertFrom-Json).Count
$TuDoJsonCount = (Get-Content $TuDoJson -Raw | ConvertFrom-Json).Count

Write-Host ""
Write-Host "nhanvat.json: $NhanVatJsonCount documents"
Write-Host "taikhoan.json: $TaiKhoanJsonCount documents"
Write-Host "classnhanvat.json: $ClassNhanVatJsonCount documents"
Write-Host "tuido.json: $TuDoJsonCount documents"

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

$JSCheckCurrent = @"
var adminDb = db.getSiblingDB('admin');
adminDb.auth(process.env.MONGO_INITDB_ROOT_USERNAME, process.env.MONGO_INITDB_ROOT_PASSWORD);
var dbInst = db.getSiblingDB(process.env.MONGO_INITDB_DATABASE);

print('COUNT_NV=' + dbInst.nhanvat.countDocuments({}));
print('COUNT_TK=' + dbInst.taikhoan.countDocuments({}));
print('COUNT_CNV=' + dbInst.classnhanvat.countDocuments({}));
print('COUNT_TD=' + dbInst.tuido.countDocuments({}));
"@

$CountOutput = $JSCheckCurrent | docker compose exec -T mongodb mongosh --quiet 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi kiểm tra dữ liệu hiện tại (Exit code: $LASTEXITCODE)"
    exit 1
}

$ExistingNhanVat = 0
$ExistingTaiKhoan = 0
$ExistingClassNhanVat = 0
$ExistingTuDo = 0

foreach ($line in $CountOutput) {
    if ($line -match "COUNT_NV=(\d+)$") { $ExistingNhanVat = [int]$matches[1] }
    if ($line -match "COUNT_TK=(\d+)$") { $ExistingTaiKhoan = [int]$matches[1] }
    if ($line -match "COUNT_CNV=(\d+)$") { $ExistingClassNhanVat = [int]$matches[1] }
    if ($line -match "COUNT_TD=(\d+)$") { $ExistingTuDo = [int]$matches[1] }
}

Write-Host "  nhanvat: $ExistingNhanVat documents"
Write-Host "  taikhoan: $ExistingTaiKhoan documents"
Write-Host "  classnhanvat: $ExistingClassNhanVat documents"
Write-Host "  tuido: $ExistingTuDo documents"

if (($ExistingNhanVat -gt 0 -or $ExistingTaiKhoan -gt 0 -or $ExistingClassNhanVat -gt 0 -or $ExistingTuDo -gt 0) -and -not $Replace) {
    Write-Error "Collection đã có dữ liệu. Phải dùng cờ -Replace để tiếp tục."
    exit 1
}

# Xóa dữ liệu cũ nếu dùng cờ -Replace
if ($Replace -and ($ExistingNhanVat -gt 0 -or $ExistingTaiKhoan -gt 0 -or $ExistingClassNhanVat -gt 0 -or $ExistingTuDo -gt 0)) {
    Write-Host ""
    Write-Host "Xóa dữ liệu cũ (deleteMany)..." -ForegroundColor Yellow
    
    $JSDelete = @"
var adminDb = db.getSiblingDB('admin');
adminDb.auth(process.env.MONGO_INITDB_ROOT_USERNAME, process.env.MONGO_INITDB_ROOT_PASSWORD);
var dbInst = db.getSiblingDB(process.env.MONGO_INITDB_DATABASE);

dbInst.nhanvat.deleteMany({});
dbInst.taikhoan.deleteMany({});
dbInst.classnhanvat.deleteMany({});
dbInst.tuido.deleteMany({});
print('Deleted old data.');
"@
    $DeleteOutput = $JSDelete | docker compose exec -T mongodb mongosh --quiet 2>&1
    Write-Host ($DeleteOutput | Out-String)
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Lỗi khi xóa dữ liệu cũ (Exit code: $LASTEXITCODE)"
        exit 1
    }
}

# Tắt tạm Stop-on-Error để mongoimport không làm dừng script
$OldErrorPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"

# Import Collection 1: nhanvat
Write-Host ""
Write-Host "Import nhanvat..." -ForegroundColor Yellow
$ImportNhanVatOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection nhanvat --file /imports/person1/nhanvat.json --jsonArray" 2>&1
Write-Host ($ImportNhanVatOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import nhanvat thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

# Import Collection 2: taikhoan
Write-Host ""
Write-Host "Import taikhoan..." -ForegroundColor Yellow
$ImportTaiKhoanOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection taikhoan --file /imports/person1/taikhoan.json --jsonArray" 2>&1
Write-Host ($ImportTaiKhoanOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import taikhoan thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

# Import Collection 3: classnhanvat
Write-Host ""
Write-Host "Import classnhanvat..." -ForegroundColor Yellow
$ImportClassNhanVatOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection classnhanvat --file /imports/person1/classnhanvat.json --jsonArray" 2>&1
Write-Host ($ImportClassNhanVatOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import classnhanvat thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

# Import Collection 4: tuido
Write-Host ""
Write-Host "Import tuido..." -ForegroundColor Yellow
$ImportTuDoOutput = docker compose exec -T mongodb sh -lc "mongoimport --username `$MONGO_INITDB_ROOT_USERNAME --password `$MONGO_INITDB_ROOT_PASSWORD --authenticationDatabase admin --db `$MONGO_INITDB_DATABASE --collection tuido --file /imports/person1/tuido.json --jsonArray" 2>&1
Write-Host ($ImportTuDoOutput | Out-String)
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import tuido thất bại (Exit code: $LASTEXITCODE)"
    exit 1
}

# Bật lại ErrorActionPreference như ban đầu
$ErrorActionPreference = $OldErrorPreference

# Kiểm tra sau Import
Write-Host ""
Write-Host "=== Kiểm tra sau import ===" -ForegroundColor Cyan

$JSCheckFinal = @"
var adminDb = db.getSiblingDB('admin');
adminDb.auth(process.env.MONGO_INITDB_ROOT_USERNAME, process.env.MONGO_INITDB_ROOT_PASSWORD);
var dbInst = db.getSiblingDB(process.env.MONGO_INITDB_DATABASE);

print('FINAL_NV=' + dbInst.nhanvat.countDocuments({}));
print('FINAL_TK=' + dbInst.taikhoan.countDocuments({}));
print('FINAL_CNV=' + dbInst.classnhanvat.countDocuments({}));
print('FINAL_TD=' + dbInst.tuido.countDocuments({}));
"@

$CheckOutput = $JSCheckFinal | docker compose exec -T mongodb mongosh --quiet 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi kiểm tra dữ liệu sau import (Exit code: $LASTEXITCODE)"
    exit 1
}

$FinalNhanVat = 0
$FinalTaiKhoan = 0
$FinalClassNhanVat = 0
$FinalTuDo = 0

foreach ($line in $CheckOutput) {
    if ($line -match "FINAL_NV=(\d+)$") { $FinalNhanVat = [int]$matches[1] }
    if ($line -match "FINAL_TK=(\d+)$") { $FinalTaiKhoan = [int]$matches[1] }
    if ($line -match "FINAL_CNV=(\d+)$") { $FinalClassNhanVat = [int]$matches[1] }
    if ($line -match "FINAL_TD=(\d+)$") { $FinalTuDo = [int]$matches[1] }
}

Write-Host ""
Write-Host "| Collection           | JSON | MongoDB |"
Write-Host "|----------------------|------|---------|"
Write-Host "| nhanvat              | $NhanVatJsonCount    | $FinalNhanVat       |"
Write-Host "| taikhoan             | $TaiKhoanJsonCount    | $FinalTaiKhoan       |"
Write-Host "| classnhanvat         | $ClassNhanVatJsonCount    | $FinalClassNhanVat       |"
Write-Host "| tuido                | $TuDoJsonCount    | $FinalTuDo       |"

if ($FinalNhanVat -ne $NhanVatJsonCount -or $FinalTaiKhoan -ne $TaiKhoanJsonCount -or $FinalClassNhanVat -ne $ClassNhanVatJsonCount -or $FinalTuDo -ne $TuDoJsonCount) {
    Write-Error "Số lượng document sau import không khớp!"
    exit 1
}

Write-Host ""
Write-Host "=== Import hoàn thành ===" -ForegroundColor Green