param(
    [string]$Neo4jUser = "neo4j",
    [string]$Neo4jPassword = "neo4jpassword"
)

$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ProjectDir = Split-Path -Parent $ScriptDir
$DataDir = Join-Path $ProjectDir "data"

Write-Host "=== Import Person 2 Neo4j ===" -ForegroundColor Cyan

# Kiểm tra file
$TaiKhoanJson = Join-Path $DataDir "mongodb\person1\taikhoan.json"
$NhanVatJson = Join-Path $DataDir "mongodb\person1\nhanvat.json"
$ClassesJson = Join-Path $DataDir "neo4j\person2\classes.json"

if (-not (Test-Path $TaiKhoanJson)) { Write-Error "Không tìm thấy: $TaiKhoanJson"; exit 1 }
if (-not (Test-Path $NhanVatJson)) { Write-Error "Không tìm thấy: $NhanVatJson"; exit 1 }
if (-not (Test-Path $ClassesJson)) { Write-Error "Không tìm thấy: $ClassesJson"; exit 1 }

Write-Host "Kiểm tra Neo4j container..." -ForegroundColor Yellow
$MaxWait = 60
$Waited = 0
$Neo4jReady = $false
while ($Waited -lt $MaxWait) {
    # cypher-shell returns 0 if connection succeeds
    $Output = docker compose exec -T neo4j cypher-shell -u $Neo4jUser -p $Neo4jPassword "RETURN 1" 2>&1
    if ($LASTEXITCODE -eq 0) {
        $Neo4jReady = $true
        Write-Host "Neo4j: READY" -ForegroundColor Green
        break
    }
    Write-Host "Chờ Neo4j ready... ($Waited/$MaxWait s)"
    Start-Sleep 5
    $Waited += 5
}

if (-not $Neo4jReady) {
    Write-Error "Neo4j không ready sau ${MaxWait}s."
    exit 1
}

Write-Host "Tạo Constraints..." -ForegroundColor Yellow
$CypherConstraints = @"
CREATE CONSTRAINT player_id IF NOT EXISTS FOR (p:Player) REQUIRE p.playerId IS UNIQUE;
CREATE CONSTRAINT character_id IF NOT EXISTS FOR (c:Character) REQUIRE c.characterId IS UNIQUE;
CREATE CONSTRAINT class_id IF NOT EXISTS FOR (cl:Class) REQUIRE cl.classId IS UNIQUE;
"@
$CypherConstraints | docker compose exec -T neo4j cypher-shell -u $Neo4jUser -p $Neo4jPassword
if ($LASTEXITCODE -ne 0) { Write-Error "Lỗi tạo constraint"; exit 1 }

Write-Host "Tạo Cypher commands..." -ForegroundColor Yellow

$tkData = Get-Content $TaiKhoanJson -Raw | ConvertFrom-Json
$nvData = Get-Content $NhanVatJson -Raw | ConvertFrom-Json
$clData = Get-Content $ClassesJson -Raw | ConvertFrom-Json

$Cypher = ""

# MERGE Players
foreach ($tk in $tkData) {
    $Cypher += "MERGE (p:Player {playerId: '$($tk.maTaiKhoan)'});`n"
}

# MERGE Characters
foreach ($nv in $nvData) {
    $Cypher += "MERGE (c:Character {characterId: '$($nv.maNhanVat)', name: '$($nv.tenNhanVat)'});`n"
}

# MERGE Classes
foreach ($cl in $clData) {
    $Cypher += "MERGE (cl:Class {classId: '$($cl.classId)', className: '$($cl.className)'});`n"
}

# MERGE OWNS Relationship
foreach ($nv in $nvData) {
    if (-not [string]::IsNullOrWhiteSpace($nv.maTaiKhoan)) {
        $Cypher += "MATCH (p:Player {playerId: '$($nv.maTaiKhoan)'}), (c:Character {characterId: '$($nv.maNhanVat)'}) MERGE (p)-[:OWNS]->(c);`n"
    }
}

# MERGE HAS_CLASS Relationship
foreach ($nv in $nvData) {
    if (-not [string]::IsNullOrWhiteSpace($nv.maClass)) {
        $Cypher += "MATCH (c:Character {characterId: '$($nv.maNhanVat)'}), (cl:Class {classId: '$($nv.maClass)'}) MERGE (c)-[:HAS_CLASS]->(cl);`n"
    }
}

Write-Host "Executing Cypher import..." -ForegroundColor Yellow
$Cypher | docker compose exec -T neo4j cypher-shell -u $Neo4jUser -p $Neo4jPassword
if ($LASTEXITCODE -ne 0) { Write-Error "Lỗi import data"; exit 1 }

Write-Host "Import hoàn thành!" -ForegroundColor Green
