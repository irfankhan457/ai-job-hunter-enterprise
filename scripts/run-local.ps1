# Start Postgres + Redis, then run the Spring Boot app (local profile).
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot

function Resolve-Mvn {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { return "mvn" }
    $local = Join-Path $Root ".tools\apache-maven-3.9.9\bin\mvn.cmd"
    if (Test-Path $local) { return $local }
    throw "Maven not found. Install Maven 3.9+ or place it under .tools/apache-maven-3.9.9"
}

$envFile = Join-Path $Root ".env"
if (-not (Test-Path $envFile)) {
    Write-Host "Creating .env with generated secrets (not committed)"
    $jwt = [Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }) -as [byte[]])
    $dbPass = -join ((48..57 + 65..90 + 97..122 | Get-Random -Count 24 | ForEach-Object { [char]$_ }))
    $redisPass = -join ((48..57 + 65..90 + 97..122 | Get-Random -Count 24 | ForEach-Object { [char]$_ }))
    @"
SPRING_PROFILES_ACTIVE=local
APP_CORS_ORIGINS=http://localhost:4200
SERVER_PORT=8080
POSTGRES_DB=aijobhunter
POSTGRES_USER=aijh
POSTGRES_PASSWORD=$dbPass
DATABASE_URL=jdbc:postgresql://localhost:5432/aijobhunter
DATABASE_USER=aijh
DATABASE_PASSWORD=$dbPass
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=$redisPass
APP_REDIS_ENABLED=true
JWT_SECRET=$jwt
JWT_ACCESS_TOKEN_MINUTES=15
JWT_REFRESH_TOKEN_DAYS=14
XAI_API_KEY=
AI_ENABLED=false
"@ | Set-Content -Path $envFile -Encoding UTF8
}
# Load .env into process for Maven
Get-Content $envFile | ForEach-Object {
    if ($_ -match '^\s*#' -or $_ -notmatch '=') { return }
    $k, $v = $_.Split('=', 2)
    [Environment]::SetEnvironmentVariable($k.Trim(), $v.Trim(), 'Process')
}

Write-Host "==> Starting Postgres and Redis"
Push-Location $Root
try {
    docker compose up -d postgres redis
} finally {
    Pop-Location
}

Write-Host "==> Starting backend (spring-boot:run -pl app)"
if (-not $env:SPRING_PROFILES_ACTIVE) {
    $env:SPRING_PROFILES_ACTIVE = "local"
}
$mvn = Resolve-Mvn
Push-Location (Join-Path $Root "backend")
try {
    & $mvn -pl app spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw "spring-boot:run failed ($LASTEXITCODE)" }
} finally {
    Pop-Location
}
