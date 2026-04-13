# Build and start the full KidneyLand stack (Docker Compose).
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

Write-Host "KidneyLand — Docker Compose" -ForegroundColor Cyan

# MySQL must be up before we ensure schemas exist (initdb.d only runs on empty volume).
Write-Host "Starting MySQL and waiting until healthy..." -ForegroundColor Yellow
docker compose up -d mysql
$ok = $false
for ($i = 0; $i -lt 45; $i++) {
    $status = docker inspect --format '{{if .State.Health}}{{.State.Health.Status}}{{else}}none{{end}}' mysql-db 2>$null
    if ($status -eq "healthy") {
        $ok = $true
        break
    }
    Start-Sleep -Seconds 2
}
if (-not $ok) {
    Write-Host "MySQL did not become healthy in time. Check: docker compose logs mysql-db" -ForegroundColor Red
    exit 1
}

& "$ProjectRoot\scripts\ensure-mysql-databases.ps1"
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Building / starting all services (--remove-orphans clears old collaboration-h2)..." -ForegroundColor Yellow
docker compose up -d --build --remove-orphans

if ($LASTEXITCODE -ne 0) {
    Write-Host "docker compose failed (exit $LASTEXITCODE)." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "Stack is starting. Wait 1–2 minutes for Eureka + registration, then open:" -ForegroundColor Green
Write-Host "  Web UI:     http://localhost:4200" -ForegroundColor White
Write-Host "  API GW:     http://localhost:8080" -ForegroundColor White
Write-Host "  Eureka:     http://localhost:8761" -ForegroundColor White
Write-Host "  Config:     http://localhost:8888" -ForegroundColor White
Write-Host "  phpMyAdmin: http://localhost:8084  (MySQL: user_db, collaboration_db, rendezvous_db)" -ForegroundColor White
Write-Host ""
Write-Host "If a service still loops: docker compose logs collaboration-service-1 rendezvous-service" -ForegroundColor DarkGray
Write-Host "Logs (all):  docker compose logs -f" -ForegroundColor DarkGray
Write-Host "Stop:        docker compose down" -ForegroundColor DarkGray
