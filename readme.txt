docker compose up -d mongodb
docker ps    
      
lệnh để xóa database
docker-compose down -v
lệnh để dựng lại database mới 
docker-compose up -d
docker-compose --profile full up -d

xóa dữ liệu build cũ của java
mvn clean 
mvn clean package
mvn clean package -DskipTests
chạy lại ứng dụng 
$env:MONGODB_URI="mongodb://root:rootpassword@localhost:27018/rpg_nosql?authSource=admin"
nạp dữ liệu 
.\scripts\import-person1-mongodb.ps1 -Replace
.\scripts\import-person2-mongodb.ps1  
Get-ChildItem -Path src -Recurse -File | Select-String "RedisAutoConfiguration"
mvn dependency:tree | Select-String "spring-data-redis|lettuce|starter-data-redis"
java -jar target\rpg-nosql-admin-app.jar --spring.profiles.active=docker



docker exec rpg-nosql-admin-redis-1 redis-cli ZREVRANGE leaderboard:boss:current 0 -1 WITHSCORES

docker exec rpg-nosql-admin-redis-1 redis-cli ZADD leaderboard:boss:current \
  4250 "TK001" \
  3980 "TK002" \
  3710 "TK004" \
  3520 "TK005" \
  3200 "TK006" \
  2850 "TK007" \
  1640 "TK003"

docker exec rpg-nosql-admin-redis-1 redis-cli ZADD leaderboard:recharge:current \
  850000 "TK005" \
  720000 "TK001" \
  650000 "TK004" \
  520000 "TK006" \
  480000 "TK002" \
  310000 "TK007" \
  120000 "TK003"

Kiểm tra lại:
docker exec rpg-nosql-admin-redis-1 redis-cli ZREVRANGE leaderboard:boss:current 0 -1 WITHSCORES
docker start rpg-nosql-admin-redis-1
docker exec -it rpg-nosql-admin-redis-1 redis-cli ZREVRANGE leaderboard:boss:current 0 -1 WITHSCORES
docker exec -it rpg-nosql-admin-redis-1 redis-cli ZADD leaderboard:boss:current 4250 "TK001" 3980 "TK002" 3710 "TK004" 3520 "TK005" 3200 "TK006" 2850 "TK007" 1640 "TK003"
docker exec -it rpg-nosql-admin-redis-1 redis-cli ZADD leaderboard:recharge:current 850000 "TK005" 720000 "TK001" 650000 "TK004" 520000 "TK006" 480000 "TK002" 310000 "TK007" 120000 "TK003"