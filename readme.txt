docker compose up -d mongodb
docker ps    
.\scripts\import-person1-mongodb.ps1 -Replace
.\scripts\import-person2-mongodb.ps1        