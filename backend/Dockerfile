# syntax=docker/dockerfile:1

FROM maven:3.9.9-eclipse-temurin-24 AS build
WORKDIR /workspace

# Parent + all module POMs (layer cache). Must match reactor modules in pom.xml.
COPY pom.xml .
COPY common/pom.xml common/pom.xml
COPY agent-runtime/pom.xml agent-runtime/pom.xml
COPY agent-orchestrator/pom.xml agent-orchestrator/pom.xml
COPY agent-tools/pom.xml agent-tools/pom.xml
COPY profile-intelligence/pom.xml profile-intelligence/pom.xml
COPY document-platform/pom.xml document-platform/pom.xml
COPY resume-parser/pom.xml resume-parser/pom.xml
COPY ai-platform/pom.xml ai-platform/pom.xml
COPY candidate-intelligence/pom.xml candidate-intelligence/pom.xml
COPY job-intelligence/pom.xml job-intelligence/pom.xml
COPY resume-optimizer/pom.xml resume-optimizer/pom.xml
COPY application-management/pom.xml application-management/pom.xml
COPY interview-intelligence/pom.xml interview-intelligence/pom.xml
COPY company-intelligence/pom.xml company-intelligence/pom.xml
COPY recruiter-intelligence/pom.xml recruiter-intelligence/pom.xml
COPY analytics-dashboard/pom.xml analytics-dashboard/pom.xml
COPY ai-career-coach/pom.xml ai-career-coach/pom.xml
COPY cover-letter-intelligence/pom.xml cover-letter-intelligence/pom.xml
COPY identity/pom.xml identity/pom.xml
COPY profile/pom.xml profile/pom.xml
COPY jobs/pom.xml jobs/pom.xml
COPY matching/pom.xml matching/pom.xml
COPY applications/pom.xml applications/pom.xml
COPY ai/pom.xml ai/pom.xml
COPY notifications/pom.xml notifications/pom.xml
COPY billing/pom.xml billing/pom.xml
COPY app/pom.xml app/pom.xml

RUN mvn -B -q -DskipTests dependency:go-offline || true

COPY . .
RUN mvn -B -DskipTests package

FROM eclipse-temurin:24-jre
# curl required for Compose/K8s-style healthchecks against Actuator
USER root
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*
RUN groupadd -r aijh && useradd -r -g aijh aijh
WORKDIR /app
COPY --from=build /workspace/app/target/app-*.jar /app/app.jar
RUN chown aijh:aijh /app/app.jar
USER aijh
EXPOSE 8080
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=10 \
  CMD curl -fsS http://127.0.0.1:8080/actuator/health/readiness >/dev/null || exit 1
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
