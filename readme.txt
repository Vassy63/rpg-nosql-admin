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

