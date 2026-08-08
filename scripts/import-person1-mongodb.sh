#!/bin/bash
# =============================================================
# import-person1-mongodb.sh
# Import dữ liệu Person 1 vào MongoDB: taikhoan, nhanvat, tuido và classnhanvat.
# Chỉ import collection của người thứ 1. Không drop DB.
# Usage:
#   ./scripts/import-person1-mongodb.sh
#   ./scripts/import-person1-mongodb.sh --replace
# =============================================================

set -e

REPLACE=false
for arg in "$@"; do
    if [ "$arg" = "--replace" ]; then
        REPLACE=true
    fi
done

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
DATA_DIR="$PROJECT_DIR/data/mongodb/person1"

# Đọc .env
ENV_FILE="$PROJECT_DIR/.env"
if [ -f "$ENV_FILE" ]; then
    export $(grep -v '^#' "$ENV_FILE" | xargs)
fi

MONGO_USER="${MONGO_USER:-root}"
MONGO_PASSWORD="${MONGO_PASSWORD:-rootpassword}"
MONGO_DB="${MONGO_DB:-rpg_nosql}"

echo "=== Import Person 1 MongoDB ==="
echo "Database: $MONGO_DB"
echo "Data dir: $DATA_DIR"

if [ "$REPLACE" = true ]; then
    echo "[WARNING] Chế độ REPLACE - dữ liệu cũ sẽ bị xóa!"
else
    echo "Chế độ: Append"
fi

# Kiểm tra file JSON
TK_JSON="$DATA_DIR/taikhoan.json"
NV_JSON="$DATA_DIR/nhanvat.json"
TD_JSON="$DATA_DIR/tuido.json"
CNV_JSON="$DATA_DIR/classnhanvat.json"

if [ ! -f "$TK_JSON" ]; then
    echo "ERROR: Không tìm thấy $TK_JSON"
    exit 1
fi
if [ ! -f "$NV_JSON" ]; then
    echo "ERROR: Không tìm thấy $NV_JSON"
    exit 1
fi
if [ ! -f "$TD_JSON" ]; then
    echo "ERROR: Không tìm thấy $TD_JSON"
    exit 1
fi
if [ ! -f "$CNV_JSON" ]; then
    echo "ERROR: Không tìm thấy $CNV_JSON"
    exit 1
fi

TK_COUNT=$(python3 -c "import json; print(len(json.load(open('$TK_JSON'))))" 2>/dev/null || echo "?")
NV_COUNT=$(python3 -c "import json; print(len(json.load(open('$NV_JSON'))))" 2>/dev/null || echo "?")
TD_COUNT=$(python3 -c "import json; print(len(json.load(open('$TD_JSON'))))" 2>/dev/null || echo "?")
CNV_COUNT=$(python3 -c "import json; print(len(json.load(open('$CNV_JSON'))))" 2>/dev/null || echo "?")

echo ""
echo "taikhoan.json: $TK_COUNT documents"
echo "nhanvat.json: $NV_COUNT documents"
echo "tuido.json: $TD_COUNT documents"
echo "classnhanvat.json: $CNV_COUNT documents"

# Kiểm tra MongoDB healthy
echo ""
echo "Kiểm tra MongoDB container..."
MAX_WAIT=60
WAITED=0
while [ $WAITED -lt $MAX_WAIT ]; do
    HEALTH=$(docker compose ps --format json 2>/dev/null | python3 -c "import sys, json; data=sys.stdin.read(); items=[json.loads(l) for l in data.splitlines() if l]; print(next((i.get('Health','') for i in items if i.get('Service')=='mongodb'), ''))" 2>/dev/null || echo "")
    if [ "$HEALTH" = "healthy" ]; then
        echo "MongoDB: HEALTHY"
        break
    fi
    echo "Chờ MongoDB healthy... ($WAITED/${MAX_WAIT}s)"
    sleep 5
    WAITED=$((WAITED + 5))
done

if [ $WAITED -ge $MAX_WAIT ]; then
    echo "ERROR: MongoDB không healthy sau ${MAX_WAIT}s"
    exit 1
fi

DROP_FLAG=""
if [ "$REPLACE" = true ]; then
    DROP_FLAG="--drop"
fi

# Import taikhoan
echo ""
echo "Import taikhoan..."
docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection taikhoan \
    --file /imports/person1/taikhoan.json \
    --jsonArray \
    $DROP_FLAG

# Import nhanvat
echo ""
echo "Import nhanvat..."
docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection nhanvat \
    --file /imports/person1/nhanvat.json \
    --jsonArray \
    $DROP_FLAG

# Import tuido
echo ""
echo "Import tuido..."
docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection tuido \
    --file /imports/person1/tuido.json \
    --jsonArray \
    $DROP_FLAG

# Import classnhanvat
echo ""
echo "Import classnhanvat..."
docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection classnhanvat \
    --file /imports/person1/classnhanvat.json \
    --jsonArray \
    $DROP_FLAG

# Kiểm tra sau import
echo ""
echo "=== Kiểm tra sau import ==="
AFTER_TK=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').taikhoan.countDocuments()" 2>/dev/null | tail -1)
AFTER_NV=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').nhanvat.countDocuments()" 2>/dev/null | tail -1)
AFTER_TD=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').tuido.countDocuments()" 2>/dev/null | tail -1)
AFTER_CNV=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').classnhanvat.countDocuments()" 2>/dev/null | tail -1)

echo ""
echo "| Collection           | JSON | MongoDB |"
echo "|----------------------|------|---------|"
printf "| %-20s | %-4s | %-7s |\n" "taikhoan" "$TK_COUNT" "$AFTER_TK"
printf "| %-20s | %-4s | %-7s |\n" "nhanvat" "$NV_COUNT" "$AFTER_NV"
printf "| %-20s | %-4s | %-7s |\n" "tuido" "$TD_COUNT" "$AFTER_TD"
printf "| %-20s | %-4s | %-7s |\n" "classnhanvat" "$CNV_COUNT" "$AFTER_CNV"

echo ""
echo "=== Import hoàn thành ==="