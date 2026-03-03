$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "KidneyLand Microservices Startup" -ForegroundColor Cyan
Write-Host "=================================" -ForegroundColor Cyan

# 1. Config Server (port 8888)
Write-Host "`n[1/5] Starting Config Server on port 8888..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Config-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 15

# 2. Discovery (Eureka) - port 8761
Write-Host "[2/5] Starting Discovery Service (Eureka) on port 8761..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Discovery-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 20

# 3. Gateway - port 8080
Write-Host "[3/5] Starting API Gateway on port 8080..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Gateway-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 15

# 4. Collaboration Service - Instance 1 (port 8085)
Write-Host "[4/6] Starting Collaboration Service Instance 1 on port 8085..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8085`""
Start-Sleep -Seconds 5

# 5. Collaboration Service - Instance 2 (port 8086)
Write-Host "[5/6] Starting Collaboration Service Instance 2 on port 8086..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8086`""
Start-Sleep -Seconds 5

# 6. Collaboration Service - Instance 3 (port 8087)
Write-Host "[6/6] Starting Collaboration Service Instance 3 on port 8087..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8087`""

Write-Host "`n=================================" -ForegroundColor Green
Write-Host "All services are starting in separate windows." -ForegroundColor Green
Write-Host "Wait ~60 seconds for full startup, then:" -ForegroundColor Green
Write-Host "  - Eureka:    http://localhost:8761" -ForegroundColor White
Write-Host "  - Gateway:   http://localhost:8080" -ForegroundColor White
Write-Host "  - Config:    http://localhost:8888" -ForegroundColor White
Write-Host "  - API:       http://localhost:8080/collaboration-service/..." -ForegroundColor White
Write-Host "=================================" -ForegroundColor Green