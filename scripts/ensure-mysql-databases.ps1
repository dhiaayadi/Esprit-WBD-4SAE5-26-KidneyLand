# Creates collaboration_db + rendezvous_db and grants admin (fixes volumes where initdb.d did not run).
# Docker's MYSQL_USER only gets ALL on MYSQL_DATABASE (user_db); extra schemas need explicit GRANT.
$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $ProjectRoot

# Do not use mysql -e with a multiline PowerShell string (Windows often splits args wrong).
$sql = @'
CREATE DATABASE IF NOT EXISTS collaboration_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS rendezvous_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON `collaboration_db`.* TO 'admin'@'%';
GRANT ALL PRIVILEGES ON `rendezvous_db`.* TO 'admin'@'%';
FLUSH PRIVILEGES;
'@

Write-Host "Ensuring MySQL databases + admin grants (collaboration_db, rendezvous_db)..." -ForegroundColor Yellow
$sql | docker compose exec -T -i mysql mysql -uroot -proot
if ($LASTEXITCODE -ne 0) {
    Write-Host "Failed. Is MySQL running? Try: docker compose up -d mysql" -ForegroundColor Red
    exit $LASTEXITCODE
}
Write-Host "OK. Restart collaboration / rendezvous containers if they were already failing." -ForegroundColor Green
