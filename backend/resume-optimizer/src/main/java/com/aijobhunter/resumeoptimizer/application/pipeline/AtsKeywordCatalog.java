package com.aijobhunter.resumeoptimizer.application.pipeline;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ATS-oriented skill / keyword extraction and normalization for job-specific optimization.
 */
public final class AtsKeywordCatalog {

    private AtsKeywordCatalog() {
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
            Map.entry("ml", "machine learning"),
            Map.entry("ci/cd", "ci/cd"),
            Map.entry("rest api", "rest"),
            Map.entry("micro-services", "microservices"));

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
            "ci/cd",
            "agile",
            "scrum",
            "leadership",
            "communication",
            "system design",
            "distributed systems",
            "observability",
            "junit",
            "maven",
            "gradle");

    private static final Pattern MULTI_WORD = Pattern.compile(
            "amazon web services|google cloud|machine learning|system design|distributed systems|spring boot|ci/cd",
            Pattern.CASE_INSENSITIVE);

    public static String normalize(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
        return ALIASES.getOrDefault(s, s);
    }

    public static Set<String> extractKeywords(String text) {
        Set<String> found = new LinkedHashSet<>();
        if (text == null || text.isBlank()) {
            return found;
        }
        String lower = text.toLowerCase(Locale.ROOT);

        Matcher multi = MULTI_WORD.matcher(lower);
        while (multi.find()) {
            String n = normalize(multi.group());
            if (KNOWN.contains(n) || ALIASES.containsValue(n)) {
                found.add(n);
            }
        }

        for (String skill : KNOWN) {
            if (skill.contains(" ")) {
                continue;
            }
            if (containsToken(lower, skill)) {
                found.add(skill);
            }
        }

        // free-form tokens that look technical
        for (String token : lower.split("[^a-z0-9+#./-]+")) {
            String n = normalize(token);
            if (n.length() >= 2 && KNOWN.contains(n)) {
                found.add(n);
            }
        }
        return found;
    }

    private static boolean containsToken(String haystack, String needle) {
        int idx = 0;
        while ((idx = haystack.indexOf(needle, idx)) >= 0) {
            boolean leftOk = idx == 0 || !Character.isLetterOrDigit(haystack.charAt(idx - 1));
            int end = idx + needle.length();
            boolean rightOk = end >= haystack.length() || !Character.isLetterOrDigit(haystack.charAt(end));
            if (leftOk && rightOk) {
                return true;
            }
            idx = end;
        }
        return false;
    }
}
