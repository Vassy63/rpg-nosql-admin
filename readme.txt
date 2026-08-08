docker compose up -d mongodb
docker ps    
      
lệnh để xóa database
docker-compose down -v
lệnh để dựng lại database mới 
docker-compose up -d
xóa dữ liệu build cũ của java
mvn clean 
mvn clean package
mvn clean package -DskipTests
chạy lại ứng dụng 
$env:MONGODB_URI="mongodb://root:rootpassword@localhost:27018/rpg_nosql?authSource=admin"
nạp dữ liệu 
.\scripts\import-person1-mongodb.ps1 -Replace
.\scripts\import-person2-mongodb.ps1  
java -jar target\rpg-nosql-admin-app.jar --spring.profiles.active=docker