$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path

Write-Host "KidneyLand Microservices Startup" -ForegroundColor Cyan
Write-Host "=================================" -ForegroundColor Cyan

# MySQL for User-Service (host port 3307). Safe no-op if Docker is not running.
Write-Host "`n[0/10] Ensuring MySQL is up (docker compose mysql)..." -ForegroundColor Yellow
try {
    Set-Location $ProjectRoot
    docker compose up -d mysql 2>$null
    Start-Sleep -Seconds 25
} catch {
    Write-Host "  (Docker/MySQL skipped — ensure MySQL is on localhost:3307 for User-Service.)" -ForegroundColor DarkYellow
}

# 1. Config Server (port 8888)
Write-Host "`n[1/10] Starting Config Server on port 8888..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Config-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 15

# 2. Discovery (Eureka) - port 8761
Write-Host "[2/10] Starting Discovery Service (Eureka) on port 8761..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Discovery-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 20

# 3. Gateway - port 8080
Write-Host "[3/10] Starting API Gateway on port 8080..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Gateway-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 15

# 4. User-Service - port 8081
Write-Host "[4/10] Starting User-Service on port 8081..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\User-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 10

# 5. Rendezvous-Service - port 8089
Write-Host "[5/10] Starting Rendezvous-Service on port 8089..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Rendezvous-Service`"; mvn spring-boot:run"
Start-Sleep -Seconds 10

# 6–8. Collaboration Service instances
Write-Host "[6/10] Starting Collaboration Service Instance 1 on port 8085..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8085`""
Start-Sleep -Seconds 5

Write-Host "[7/10] Starting Collaboration Service Instance 2 on port 8086..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8086`""
Start-Sleep -Seconds 5

Write-Host "[8/10] Starting Collaboration Service Instance 3 on port 8087..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\Collaboration-Service`"; mvn spring-boot:run -Dspring-boot.run.arguments=`"--server.port=8087`""
Start-Sleep -Seconds 2

Write-Host "`n[9/10] Starting Angular UI (kidneyland-ui) on port 4200..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd `"$ProjectRoot\kidneyland-ui`"; npx ng serve --open --port 4200"

Write-Host "`n=================================" -ForegroundColor Green
Write-Host "[10/10] All services are starting in separate windows." -ForegroundColor Green
Write-Host "Wait ~60 seconds for backend startup, then:" -ForegroundColor Green
Write-Host "  - Angular UI:      http://localhost:4200  (API via Gateway only)" -ForegroundColor White
Write-Host "  - Eureka:          http://localhost:8761" -ForegroundColor White
Write-Host "  - Gateway:         http://localhost:8080" -ForegroundColor White
Write-Host "  - Config:          http://localhost:8888" -ForegroundColor White
Write-Host "  - Users (via GW):  http://localhost:8080/users" -ForegroundColor White
Write-Host "  - Rendezvous (GW): http://localhost:8080/rendezvous-service/api/appointments" -ForegroundColor White
Write-Host "  - Collaboration:   http://localhost:8080/collaboration-service/api/..." -ForegroundColor White
Write-Host "=================================" -ForegroundColor Green
