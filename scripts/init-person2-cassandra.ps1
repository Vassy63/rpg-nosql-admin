param(
    [switch]$Replace
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
$DataDir = Join-Path $ProjectDir "data\mongodb\person2"

Write-Host "=== Import Person 2 Cassandra ===" -ForegroundColor Cyan
Write-Host "Data dir: $DataDir"

$GdJson = Join-Path $DataDir "giaodichvatpham.json"

if (-not (Test-Path $GdJson)) {
    Write-Error "Không tìm thấy: $GdJson"
    exit 1
}

$GdJsonContent = Get-Content $GdJson -Raw -Encoding UTF8 | ConvertFrom-Json
$GdJsonCount = $GdJsonContent.Count
Write-Host "giaodichvatpham.json: $GdJsonCount documents"

Write-Host ""
Write-Host "Kiểm tra Cassandra container..." -ForegroundColor Yellow
$MaxWait = 180
$Waited = 0
while ($Waited -lt $MaxWait) {
    $Status = docker compose ps --format json 2>$null | ConvertFrom-Json
    $CassStatus = $Status | Where-Object { $_.Service -eq "cassandra" }
    
    if ($CassStatus -and $CassStatus.Health -eq "healthy") {
        Write-Host "Cassandra: HEALTHY" -ForegroundColor Green
        break
    }
    
    Write-Host "Chờ Cassandra healthy... ($Waited/$MaxWait s)"
    Start-Sleep 5
    $Waited += 5
}

if ($Waited -ge $MaxWait) {
    Write-Error "Cassandra không healthy sau ${MaxWait}s."
    exit 1
}

Write-Host ""
Write-Host "Tạo Keyspace và Table..." -ForegroundColor Yellow

$schemaCql = @"
CREATE KEYSPACE IF NOT EXISTS rpg_logs WITH replication = {'class': 'SimpleStrategy', 'replication_factor': 1};
CREATE TABLE IF NOT EXISTS rpg_logs.player_activity_by_day (
    player_id text,
    activity_date date,
    event_time timestamp,
    activity_id text,
    action_type text,
    item_id text,
    description text,
    metadata text,
    PRIMARY KEY ((player_id, activity_date), event_time, activity_id)
) WITH CLUSTERING ORDER BY (event_time DESC, activity_id ASC);
"@

$schemaCql | docker compose exec -T cassandra cqlsh
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi tạo schema."
    exit 1
}

Write-Host "Kiểm tra số row hiện tại..."
$countBeforeCql = "SELECT COUNT(*) FROM rpg_logs.player_activity_by_day;"
$countBeforeOutput = $countBeforeCql | docker compose exec -T cassandra cqlsh
$countBefore = 0
$countMatch = $countBeforeOutput | Where-Object { $_ -match '^\s*(\d+)\s*$' }
if ($countMatch) {
    $countBefore = [int]($matches[1])
}
Write-Host "Số row trước import: $countBefore"

Write-Host ""
Write-Host "Tiến hành Import log từ giaodichvatpham..." -ForegroundColor Yellow

$importCount = 0
$cqlStatements = @()

foreach ($gd in $GdJsonContent) {
    if ($gd.trangThai -ne "success") {
        continue
    }

    $playerId = $gd.maTaiKhoan
    $activityId = $gd.maGiaoDich
    $itemId = $gd.maVatPham
    $timeStr = $gd.thoiGian.'$date'
    $datePart = $timeStr.Substring(0, 10)
    
    $actionType = ""
    $description = ""
    
    if ($gd.loaiGiaoDich -eq "purchase") {
        $actionType = "ITEM_PURCHASE"
        $description = "Mua vật phẩm $itemId"
    } elseif ($gd.loaiGiaoDich -eq "reward") {
        $actionType = "ITEM_RECEIVE"
        $description = "Nhận vật phẩm $itemId từ phần thưởng"
    } elseif ($gd.loaiGiaoDich -eq "trade") {
        $actionType = "ITEM_TRADE"
        $description = "Trao đổi vật phẩm $itemId"
    } else {
        continue
    }
    
    $metadata = "{""maGiaoDich"":""$activityId"",""loaiGiaoDich"":""$($gd.loaiGiaoDich)"",""trangThai"":""success""}"
    $metadataEscaped = $metadata -replace "'", "''"
    
    $cql = "INSERT INTO rpg_logs.player_activity_by_day (player_id, activity_date, event_time, activity_id, action_type, item_id, description, metadata) VALUES ('$playerId', '$datePart', '$timeStr', '$activityId', '$actionType', '$itemId', '$description', '$metadataEscaped');"
    $cqlStatements += $cql
    $importCount++
}

$cqlFile = Join-Path $ScriptDir "temp_import.cql"
$utf8NoBom = New-Object System.Text.UTF8Encoding $False
[System.IO.File]::WriteAllLines($cqlFile, $cqlStatements, $utf8NoBom)

docker compose cp $cqlFile cassandra:/tmp/temp_import.cql
if ($LASTEXITCODE -ne 0) {
    Write-Error "Lỗi khi copy file CQL vào container."
    Remove-Item $cqlFile
    exit 1
}

docker compose exec -T cassandra cqlsh -f /tmp/temp_import.cql
if ($LASTEXITCODE -ne 0) {
    Write-Error "Import thất bại (Exit code: $LASTEXITCODE)"
    Remove-Item $cqlFile
    exit 1
}
# Remove-Item $cqlFile
docker compose exec -T cassandra rm /tmp/temp_import.cql

Write-Host "Import thành công $importCount lệnh INSERT."

Write-Host "Kiểm tra số row sau import..."
$countAfterOutput = $countBeforeCql | docker compose exec -T cassandra cqlsh
$countAfter = 0
$countAfterMatch = $countAfterOutput | Where-Object { $_ -match '^\s*(\d+)\s*$' }
if ($countAfterMatch) {
    $countAfter = [int]($matches[1])
}
Write-Host "Số row sau import: $countAfter"

Write-Host ""
Write-Host "=== Import hoàn thành ===" -ForegroundColor Green
exit 0
