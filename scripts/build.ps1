# Build backend (Maven) and Angular frontend.
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot

function Resolve-Mvn {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { return "mvn" }
    $local = Join-Path $Root ".tools\apache-maven-3.9.9\bin\mvn.cmd"
    if (Test-Path $local) { return $local }
    throw "Maven not found. Install Maven 3.9+ or place it under .tools/apache-maven-3.9.9"
}

$mvn = Resolve-Mvn
Write-Host "==> Backend: mvn package"
Push-Location (Join-Path $Root "backend")
try {
    & $mvn -B -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw "Maven package failed ($LASTEXITCODE)" }
} finally {
    Pop-Location
}

Write-Host "==> Frontend: npm install && npm run build"
Push-Location (Join-Path $Root "frontend-ng")
try {
    if (Test-Path "package-lock.json") {
        npm ci
    } else {
        npm install
    }
    if ($LASTEXITCODE -ne 0) { throw "npm install failed" }
    npm run build
    if ($LASTEXITCODE -ne 0) { throw "npm build failed" }
} finally {
    Pop-Location
}

Write-Host "==> Build complete"
Write-Host "    Backend JAR: backend\app\target\app-*.jar"
Write-Host "    Frontend:    frontend-ng\dist\"
