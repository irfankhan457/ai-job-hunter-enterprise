# End-to-end API smoke: register -> profile -> job -> match -> application.
$ErrorActionPreference = "Stop"
$BaseUrl = if ($env:BASE_URL) { $env:BASE_URL } else { "http://localhost:8080" }
$stamp = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$email = "smoke-$stamp@example.test"
$slug = "smoke-$stamp"

Write-Host "Registering tenant at $BaseUrl"
$registerBody = @{
    organizationName = "Smoke Org"
    organizationSlug = $slug
    fullName         = "Smoke Tester"
    email            = $email
    password         = "SecurePass1!"
} | ConvertTo-Json

$register = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/auth/register" `
    -ContentType "application/json" -Body $registerBody
$token = $register.accessToken
$headers = @{ Authorization = "Bearer $token" }

Write-Host "Upserting profile"
$profileBody = @{
    headline           = "Senior Java Engineer"
    summary            = "Enterprise backend engineer"
    location           = "Remote"
    remotePreference   = "REMOTE"
    seniority          = "SENIOR"
    desiredSalaryMin   = 150000
    desiredSalaryMax   = 200000
    salaryCurrency     = "USD"
    resumeText         = "Java Spring Boot PostgreSQL Kafka"
    skills             = @(
        @{ name = "Java"; proficiency = "EXPERT" }
        @{ name = "Spring Boot"; proficiency = "ADVANCED" }
    )
    experiences        = @()
    educations         = @()
} | ConvertTo-Json -Depth 5

Invoke-RestMethod -Method Put -Uri "$BaseUrl/api/v1/profiles/me" `
    -Headers $headers -ContentType "application/json" -Body $profileBody | Out-Null

Write-Host "Creating job"
$jobBody = @{
    title          = "Senior Java Engineer"
    company        = "Smoke Co"
    location       = "Remote"
    remoteAllowed  = $true
    seniority      = "SENIOR"
    description    = "Build Java Spring Boot services with PostgreSQL"
    skillsText     = "Java, Spring Boot, PostgreSQL"
} | ConvertTo-Json

$job = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/jobs" `
    -Headers $headers -ContentType "application/json" -Body $jobBody
$jobId = $job.id

Write-Host "Running matches"
Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/matches/run" `
    -Headers $headers -ContentType "application/json" -Body '{"minScore":0}' | Out-Null

Write-Host "Creating application (legacy Gen-1 tracker)"
$appBody = @{ jobId = $jobId; notes = "smoke" } | ConvertTo-Json
# Gen-2 application-management owns POST /api/v1/applications; legacy remains at /legacy/applications
Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/legacy/applications" `
    -Headers $headers -ContentType "application/json" -Body $appBody | Out-Null

Write-Host "Health check"
$health = Invoke-RestMethod -Method Get -Uri "$BaseUrl/actuator/health"
Write-Host "  status=$($health.status)"

Write-Host "Readiness probe"
Invoke-RestMethod -Method Get -Uri "$BaseUrl/actuator/health/readiness" | Out-Null

Write-Host "Smoke flow OK (Gen-1 happy path)"
