package com.aijobhunter.jobintelligence.application.pipeline;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JobSkillCatalog {

    private JobSkillCatalog() {
    }

    public static final Map<String, String> ALIASES = Map.ofEntries(
            Map.entry("js", "javascript"),
            Map.entry("ts", "typescript"),
            Map.entry("node.js", "nodejs"),
            Map.entry("node", "nodejs"),
            Map.entry("k8s", "kubernetes"),
            Map.entry("postgres", "postgresql"),
            Map.entry("aws", "amazon web services"),
            Map.entry("gcp", "google cloud"),
            Map.entry("spring boot", "spring"),
            Map.entry("react.js", "react"),
            Map.entry("c#", "csharp"),
            Map.entry("ml", "machine learning"));

    public static final Set<String> KNOWN = Set.of(
            "java",
            "python",
            "javascript",
            "typescript",
            "go",
            "rust",
            "kotlin",
            "csharp",
            "spring",
            "react",
            "angular",
            "vue",
            "nodejs",
            "postgresql",
            "mysql",
            "mongodb",
            "redis",
            "kafka",
            "docker",
            "kubernetes",
            "terraform",
            "amazon web services",
            "google cloud",
            "azure",
            "machine learning",
            "pytorch",
            "tensorflow",
            "spark",
            "airflow",
            "graphql",
            "rest",
            "microservices",
            "sql",
            "linux",
            "ci/cd");

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return ALIASES.getOrDefault(s, s);
    }

    public static Set<String> extractSkills(String text) {
        Set<String> found = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return found;
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String skill : KNOWN) {
            if (lower.contains(skill)) {
                found.add(skill);
            }
        }
        // also scan comma/bullet tokens
        for (String part : lower.split("[,;/|•\\n]")) {
            String n = normalize(part);
            if (KNOWN.contains(n) || ALIASES.containsKey(n)) {
                found.add(normalize(n));
            }
        }
        return found;
    }
}
