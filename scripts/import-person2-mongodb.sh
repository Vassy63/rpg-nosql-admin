#!/bin/bash
# =============================================================
# import-person2-mongodb.sh
# Import dữ liệu Person 2 vào MongoDB: vatpham và giaodichvatpham.
# Chỉ import collection của người thứ 2. Không drop DB.
# Usage:
#   ./scripts/import-person2-mongodb.sh
#   ./scripts/import-person2-mongodb.sh --replace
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
DATA_DIR="$PROJECT_DIR/data/mongodb/person2"

# Đọc .env
ENV_FILE="$PROJECT_DIR/.env"
if [ -f "$ENV_FILE" ]; then
    export $(grep -v '^#' "$ENV_FILE" | xargs)
fi

MONGO_USER="${MONGO_USER:-root}"
MONGO_PASSWORD="${MONGO_PASSWORD:-rootpassword}"
MONGO_DB="${MONGO_DB:-rpg_nosql}"

echo "=== Import Person 2 MongoDB ==="
echo "Database: $MONGO_DB"
echo "Data dir: $DATA_DIR"

if [ "$REPLACE" = true ]; then
    echo "[WARNING] Chế độ REPLACE - dữ liệu cũ sẽ bị xóa!"
else
    echo "Chế độ: Append"
fi

# Kiểm tra file JSON
VATPHAM_JSON="$DATA_DIR/vatpham.json"
GD_JSON="$DATA_DIR/giaodichvatpham.json"

if [ ! -f "$VATPHAM_JSON" ]; then
    echo "ERROR: Không tìm thấy $VATPHAM_JSON"
    exit 1
fi
if [ ! -f "$GD_JSON" ]; then
    echo "ERROR: Không tìm thấy $GD_JSON"
    exit 1
fi

VATPHAM_COUNT=$(python3 -c "import json; print(len(json.load(open('$VATPHAM_JSON'))))" 2>/dev/null || echo "?")
GD_COUNT=$(python3 -c "import json; print(len(json.load(open('$GD_JSON'))))" 2>/dev/null || echo "?")
echo ""
echo "vatpham.json: $VATPHAM_COUNT documents"
echo "giaodichvatpham.json: $GD_COUNT documents"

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

# Import vatpham
echo ""
echo "Import vatpham..."
DROP_FLAG=""
if [ "$REPLACE" = true ]; then
    DROP_FLAG="--drop"
fi

docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection vatpham \
    --file /imports/person2/vatpham.json \
    --jsonArray \
    $DROP_FLAG

# Import giaodichvatpham
echo ""
echo "Import giaodichvatpham..."
docker compose exec -T mongodb mongoimport \
    --username "$MONGO_USER" \
    --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --db "$MONGO_DB" \
    --collection giaodichvatpham \
    --file /imports/person2/giaodichvatpham.json \
    --jsonArray \
    $DROP_FLAG

# Kiểm tra sau import
echo ""
echo "=== Kiểm tra sau import ==="
AFTER_VP=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').vatpham.countDocuments()" 2>/dev/null | tail -1)
AFTER_GD=$(docker compose exec -T mongodb mongosh --quiet \
    --username "$MONGO_USER" --password "$MONGO_PASSWORD" \
    --authenticationDatabase admin \
    --eval "db.getSiblingDB('$MONGO_DB').giaodichvatpham.countDocuments()" 2>/dev/null | tail -1)

echo ""
echo "| Collection           | JSON | MongoDB |"
echo "|----------------------|------|---------|"
printf "| %-20s | %-4s | %-7s |\n" "vatpham" "$VATPHAM_COUNT" "$AFTER_VP"
printf "| %-20s | %-4s | %-7s |\n" "giaodichvatpham" "$GD_COUNT" "$AFTER_GD"

echo ""
echo "=== Import hoàn thành ==="
