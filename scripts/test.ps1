# Run backend tests (unit + integration).
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot

function Resolve-Mvn {
    if (Get-Command mvn -ErrorAction SilentlyContinue) { return "mvn" }
    $local = Join-Path $Root ".tools\apache-maven-3.9.9\bin\mvn.cmd"
    if (Test-Path $local) { return $local }
    throw "Maven not found. Install Maven 3.9+ or place it under .tools/apache-maven-3.9.9"
}

$mvn = Resolve-Mvn
Push-Location (Join-Path $Root "backend")
try {
    & $mvn -B test
    if ($LASTEXITCODE -ne 0) { throw "Maven test failed ($LASTEXITCODE)" }
} finally {
    Pop-Location
}
Write-Host "==> Backend tests passed"
