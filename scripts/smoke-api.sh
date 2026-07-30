#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
EMAIL="smoke-$(date +%s)@example.test"
SLUG="smoke-$(date +%s)"

echo "Registering tenant at $BASE_URL"
REGISTER=$(curl -sS -X POST "$BASE_URL/api/v1/auth/register" \
  -H 'Content-Type: application/json' \
  -d "{\"organizationName\":\"Smoke Org\",\"organizationSlug\":\"$SLUG\",\"fullName\":\"Smoke Tester\",\"email\":\"$EMAIL\",\"password\":\"SecurePass1!\"}")

TOKEN=$(echo "$REGISTER" | python -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")
AUTH="Authorization: Bearer $TOKEN"

echo "Upserting profile"
curl -sS -X PUT "$BASE_URL/api/v1/profiles/me" -H "$AUTH" -H 'Content-Type: application/json' -d '{
  "headline":"Senior Java Engineer",
  "summary":"Enterprise backend engineer",
  "location":"Remote",
  "remotePreference":"REMOTE",
  "seniority":"SENIOR",
  "desiredSalaryMin":150000,
  "desiredSalaryMax":200000,
  "salaryCurrency":"USD",
  "resumeText":"Java Spring Boot PostgreSQL Kafka",
  "skills":[{"name":"Java","proficiency":"EXPERT"},{"name":"Spring Boot","proficiency":"ADVANCED"}],
  "experiences":[],
  "educations":[]
}' > /dev/null

echo "Creating job"
JOB=$(curl -sS -X POST "$BASE_URL/api/v1/jobs" -H "$AUTH" -H 'Content-Type: application/json' -d '{
  "title":"Senior Java Engineer",
  "company":"Smoke Co",
  "location":"Remote",
  "remoteAllowed":true,
  "seniority":"SENIOR",
  "description":"Build Java Spring Boot services with PostgreSQL",
  "skillsText":"Java, Spring Boot, PostgreSQL"
}')
JOB_ID=$(echo "$JOB" | python -c "import sys,json; print(json.load(sys.stdin)['id'])")

echo "Running matches"
curl -sS -X POST "$BASE_URL/api/v1/matches/run" -H "$AUTH" -H 'Content-Type: application/json' -d '{"minScore":0}' > /dev/null

echo "Creating application (legacy Gen-1 tracker)"
# Gen-2 application-management owns POST /api/v1/applications; legacy remains at /legacy/applications
curl -sS -X POST "$BASE_URL/api/v1/legacy/applications" -H "$AUTH" -H 'Content-Type: application/json' \
  -d "{\"jobId\":\"$JOB_ID\",\"notes\":\"smoke\"}" > /dev/null

echo "Health / readiness"
curl -sS -f "$BASE_URL/actuator/health" > /dev/null
curl -sS -f "$BASE_URL/actuator/health/readiness" > /dev/null

echo "Smoke flow OK (Gen-1 happy path)"
