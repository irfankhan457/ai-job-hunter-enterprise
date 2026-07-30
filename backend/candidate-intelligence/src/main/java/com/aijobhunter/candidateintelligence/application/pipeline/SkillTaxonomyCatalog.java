package com.aijobhunter.candidateintelligence.application.pipeline;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Deterministic technology taxonomy and skill aliases.
 */
public final class SkillTaxonomyCatalog {

    private SkillTaxonomyCatalog() {
    }

    public static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("js", "javascript"),
            Map.entry("ts", "typescript"),
            Map.entry("node", "nodejs"),
            Map.entry("node.js", "nodejs"),
            Map.entry("react.js", "react"),
            Map.entry("reactjs", "react"),
            Map.entry("vue.js", "vue"),
            Map.entry("k8s", "kubernetes"),
            Map.entry("postgres", "postgresql"),
            Map.entry("psql", "postgresql"),
            Map.entry("aws", "amazon web services"),
            Map.entry("gcp", "google cloud"),
            Map.entry("ml", "machine learning"),
            Map.entry("ai", "artificial intelligence"),
            Map.entry("c#", "csharp"),
            Map.entry("c++", "cpp"),
            Map.entry("spring boot", "spring"),
            Map.entry("springboot", "spring"));

    public static final Map<String, Set<String>> CATEGORIES = Map.of(
            "languages",
            Set.of("java", "python", "javascript", "typescript", "go", "rust", "kotlin", "csharp", "cpp", "scala"),
            "frameworks",
            Set.of("spring", "react", "angular", "vue", "django", "flask", "dotnet", "express", "nextjs"),
            "databases",
            Set.of("postgresql", "mysql", "mongodb", "redis", "elasticsearch", "dynamodb", "cassandra"),
            "cloud_devops",
            Set.of(
                    "amazon web services",
                    "google cloud",
                    "azure",
                    "kubernetes",
                    "docker",
                    "terraform",
                    "jenkins",
                    "github actions"),
            "data_ai",
            Set.of(
                    "machine learning",
                    "artificial intelligence",
                    "tensorflow",
                    "pytorch",
                    "spark",
                    "kafka",
                    "airflow",
                    "pandas"),
            "security",
            Set.of("oauth", "oidc", "jwt", "sast", "owasp", "penetration testing"),
            "soft",
            Set.of("leadership", "communication", "mentoring", "agile", "scrum", "teamwork"));

    public static final Map<String, List<String>> ROLE_EXPECTED_SKILLS = Map.of(
            "BACKEND_ENGINEER",
            List.of("java", "spring", "postgresql", "rest", "docker"),
            "FRONTEND_ENGINEER",
            List.of("javascript", "typescript", "react", "css", "html"),
            "FULLSTACK_ENGINEER",
            List.of("javascript", "react", "java", "postgresql", "docker"),
            "DATA_ENGINEER",
            List.of("python", "spark", "sql", "kafka", "airflow"),
            "ML_ENGINEER",
            List.of("python", "machine learning", "pytorch", "pandas", "sql"),
            "DEVOPS_ENGINEER",
            List.of("kubernetes", "docker", "terraform", "amazon web services", "linux"),
            "SECURITY_ENGINEER",
            List.of("oauth", "owasp", "jwt", "networking", "linux"));

    public static String normalizeToken(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return ALIASES.getOrDefault(s, s);
    }

    public static String categoryOf(String normalizedSkill) {
        for (var e : CATEGORIES.entrySet()) {
            if (e.getValue().contains(normalizedSkill)) {
                return e.getKey();
            }
        }
        return "other";
    }

    public static Map<String, List<String>> emptyTaxonomy() {
        Map<String, List<String>> map = new LinkedHashMap<>();
        for (String k : CATEGORIES.keySet()) {
            map.put(k, new java.util.ArrayList<>());
        }
        map.put("other", new java.util.ArrayList<>());
        return map;
    }
}
