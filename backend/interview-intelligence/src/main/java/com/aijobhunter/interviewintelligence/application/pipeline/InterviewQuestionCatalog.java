package com.aijobhunter.interviewintelligence.application.pipeline;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Built-in deterministic interview question catalog (no AI).
 */
@Component
public class InterviewQuestionCatalog {

    private final List<CatalogQuestionTemplate> templates;

    public InterviewQuestionCatalog() {
        this.templates = List.copyOf(buildDefaultCatalog());
    }

    public List<CatalogQuestionTemplate> all() {
        return templates;
    }

    public List<CatalogQuestionTemplate> active() {
        return templates.stream().filter(CatalogQuestionTemplate::active).toList();
    }

    public List<String> categories() {
        return templates.stream()
                .map(t -> t.category().name())
                .distinct()
                .sorted()
                .toList();
    }

    public List<String> technologies() {
        Set<String> tech = new LinkedHashSet<>();
        for (CatalogQuestionTemplate t : templates) {
            tech.addAll(t.technologies());
        }
        return tech.stream().sorted().toList();
    }

    public List<String> difficulties() {
        return List.of(Difficulty.EASY.name(), Difficulty.MEDIUM.name(), Difficulty.HARD.name());
    }

    public List<String> experienceLevels() {
        return List.of(
                ExperienceLevel.JUNIOR.name(),
                ExperienceLevel.MID.name(),
                ExperienceLevel.SENIOR.name(),
                ExperienceLevel.STAFF.name());
    }

    private static List<CatalogQuestionTemplate> buildDefaultCatalog() {
        List<CatalogQuestionTemplate> list = new ArrayList<>();

        // Behavioral (all levels)
        list.add(entry(
                "beh-star-conflict",
                QuestionCategory.BEHAVIORAL,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("behavioral", "star", "conflict"),
                "Tell me about a time you had a conflict with a teammate. How did you resolve it?"));
        list.add(entry(
                "beh-failure",
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("behavioral", "failure"),
                "Describe a project that failed or under-delivered. What did you learn?"));
        list.add(entry(
                "beh-leadership",
                QuestionCategory.BEHAVIORAL,
                Difficulty.MEDIUM,
                Set.of(),
                Set.of(ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("lead", "manager", "staff", "principal"),
                List.of("behavioral", "leadership"),
                "Tell me about a time you influenced a decision without formal authority."));
        list.add(entry(
                "beh-deadline",
                QuestionCategory.BEHAVIORAL,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("behavioral", "priority"),
                "How do you prioritize work when multiple stakeholders have urgent requests?"));

        // Role / general engineering
        list.add(entry(
                "role-ownership",
                QuestionCategory.ROLE,
                Difficulty.MEDIUM,
                Set.of(),
                Set.of(ExperienceLevel.MID, ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("engineer", "developer", "software"),
                List.of("ownership", "role"),
                "Walk me through how you take ownership of a feature from design to production."));
        list.add(entry(
                "role-debugging",
                QuestionCategory.ROLE,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of("engineer", "developer", "sre", "backend", "fullstack"),
                List.of("debugging", "role"),
                "Describe your approach to debugging a production issue under time pressure."));
        list.add(entry(
                "role-code-review",
                QuestionCategory.ROLE,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of("engineer", "developer"),
                List.of("collaboration", "code-review"),
                "What do you look for when reviewing a teammate's pull request?"));
        list.add(entry(
                "role-senior-tradeoffs",
                QuestionCategory.ROLE,
                Difficulty.HARD,
                Set.of(),
                Set.of(ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("senior", "staff", "principal", "architect"),
                List.of("tradeoffs", "senior"),
                "Describe a technical trade-off you made that optimized for long-term maintainability over short-term speed."));

        // System design
        list.add(entry(
                "sd-url-shortener",
                QuestionCategory.SYSTEM_DESIGN,
                Difficulty.MEDIUM,
                Set.of(),
                Set.of(ExperienceLevel.MID, ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("backend", "engineer", "architect", "platform"),
                List.of("system-design", "scalability"),
                "Design a URL shortener. Cover APIs, storage, and scaling considerations."));
        list.add(entry(
                "sd-rate-limiter",
                QuestionCategory.SYSTEM_DESIGN,
                Difficulty.HARD,
                Set.of("redis"),
                Set.of(ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("backend", "platform", "sre"),
                List.of("system-design", "redis"),
                "Design a distributed rate limiter for an API gateway. How would you use Redis?"));
        list.add(entry(
                "sd-notifications",
                QuestionCategory.SYSTEM_DESIGN,
                Difficulty.MEDIUM,
                Set.of("kafka"),
                Set.of(ExperienceLevel.MID, ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("backend", "engineer"),
                List.of("system-design", "messaging"),
                "Design a notification service that can fan out email and push messages at scale."));

        // Technology — Java / Spring
        list.add(entry(
                "tech-java-concurrency",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("java"),
                Set.of(),
                Set.of(),
                List.of("java", "concurrency"),
                "Explain how you would diagnose and fix a concurrency bug in a Java service."));
        list.add(entry(
                "tech-java-gc",
                QuestionCategory.TECHNOLOGY,
                Difficulty.HARD,
                Set.of("java"),
                Set.of(ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of(),
                List.of("java", "jvm"),
                "How would you investigate high GC pause times in a Java production service?"));
        list.add(entry(
                "tech-spring-transactions",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("spring", "java"),
                Set.of(),
                Set.of(),
                List.of("spring", "transactions"),
                "Explain Spring's @Transactional propagation and a case where REQUIRED vs REQUIRES_NEW matters."));
        list.add(entry(
                "tech-spring-security",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("spring"),
                Set.of(),
                Set.of(),
                List.of("spring", "security"),
                "How would you design authentication and authorization for a multi-tenant Spring Boot API?"));

        // Technology — data / infra
        list.add(entry(
                "tech-postgres-indexes",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("postgresql", "sql"),
                Set.of(),
                Set.of(),
                List.of("postgresql", "performance"),
                "When would you choose a composite index vs a partial index in PostgreSQL?"));
        list.add(entry(
                "tech-postgres-isolation",
                QuestionCategory.TECHNOLOGY,
                Difficulty.HARD,
                Set.of("postgresql", "sql"),
                Set.of(ExperienceLevel.MID, ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of(),
                List.of("postgresql", "transactions"),
                "Explain READ COMMITTED vs REPEATABLE READ and a bug each can cause."));
        list.add(entry(
                "tech-redis-caching",
                QuestionCategory.TECHNOLOGY,
                Difficulty.EASY,
                Set.of("redis"),
                Set.of(),
                Set.of(),
                List.of("redis", "caching"),
                "Describe cache invalidation strategies you have used with Redis."));
        list.add(entry(
                "tech-kafka-ordering",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("kafka"),
                Set.of(),
                Set.of(),
                List.of("kafka", "messaging"),
                "How does Kafka guarantee (or not guarantee) message ordering, and how would you design for it?"));
        list.add(entry(
                "tech-docker-k8s",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("docker", "kubernetes"),
                Set.of(),
                Set.of(),
                List.of("kubernetes", "ops"),
                "Explain readiness vs liveness probes and a misconfiguration you have seen in Kubernetes."));
        list.add(entry(
                "tech-microservices",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of("microservices"),
                Set.of(ExperienceLevel.MID, ExperienceLevel.SENIOR, ExperienceLevel.STAFF),
                Set.of("backend", "architect"),
                List.of("architecture", "microservices"),
                "When would you keep a modular monolith instead of splitting into microservices?"));

        // Company / culture (generic, grounded when company context present via tags)
        list.add(entry(
                "company-why",
                QuestionCategory.COMPANY,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("company", "motivation"),
                "Why are you interested in this company and this role specifically?"));
        list.add(entry(
                "company-product",
                QuestionCategory.COMPANY,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("company", "product"),
                "What product or problem at this company would you most want to improve in your first 90 days?"));
        list.add(entry(
                "company-values",
                QuestionCategory.COMPANY,
                Difficulty.MEDIUM,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("company", "culture"),
                "How do you evaluate whether a company's engineering culture is a good fit for you?"));

        // Coding (text-only prompts)
        list.add(entry(
                "coding-complexity",
                QuestionCategory.CODING,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of("engineer", "developer"),
                List.of("coding", "complexity"),
                "Explain Big-O of your preferred approach to finding duplicates in a large list."));
        list.add(entry(
                "coding-api-design",
                QuestionCategory.CODING,
                Difficulty.MEDIUM,
                Set.of("rest"),
                Set.of(),
                Set.of("engineer", "backend"),
                List.of("coding", "api"),
                "Design REST endpoints for a job application tracker. Discuss idempotency and error codes."));

        // Skill placeholder questions (engine fills {skill})
        list.add(entry(
                "tech-skill-deep-dive",
                QuestionCategory.TECHNOLOGY,
                Difficulty.MEDIUM,
                Set.of(), // matched dynamically via skill placeholder
                Set.of(),
                Set.of(),
                List.of("skill", "deep-dive"),
                "Explain a production challenge you solved using {skill}. What alternatives did you consider?"));
        list.add(entry(
                "tech-skill-best-practices",
                QuestionCategory.TECHNOLOGY,
                Difficulty.EASY,
                Set.of(),
                Set.of(),
                Set.of(),
                List.of("skill", "best-practices"),
                "What best practices do you follow when working with {skill}?"));

        return list.stream()
                .sorted(Comparator.comparing(CatalogQuestionTemplate::catalogId))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static CatalogQuestionTemplate entry(
            String id,
            QuestionCategory category,
            Difficulty difficulty,
            Set<String> technologies,
            Set<ExperienceLevel> levels,
            Set<String> roleKeywords,
            List<String> tags,
            String body) {
        Set<String> techNorm = technologies.stream()
                .map(t -> t.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        Set<String> roles = roleKeywords.stream()
                .map(r -> r.toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
        return new CatalogQuestionTemplate(
                id, category, difficulty, techNorm, levels, roles, tags, true, body);
    }
}
