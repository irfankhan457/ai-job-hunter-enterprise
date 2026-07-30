package com.aijobhunter.ai.service;

import com.aijobhunter.ai.gateway.AiGateway;
import com.aijobhunter.ai.gateway.LlmRequest;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.aijobhunter.ai.prompt.PromptTemplates;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

@Service
public class SkillExtractionService {

    private static final Pattern JSON_ARRAY = Pattern.compile("\\[.*]", Pattern.DOTALL);
    private static final Set<String> FALLBACK_KEYWORDS = Set.of(
            "java", "spring", "spring boot", "kotlin", "python", "typescript", "javascript",
            "react", "angular", "vue", "node", "kubernetes", "docker", "aws", "azure", "gcp",
            "postgresql", "mysql", "mongodb", "redis", "kafka", "rabbitmq", "graphql",
            "microservices", "rest", "sql", "terraform", "ci/cd", "jenkins", "git");

    private final AiGateway aiGateway;
    private final ObjectMapper objectMapper;

    public SkillExtractionService(AiGateway aiGateway, ObjectMapper objectMapper) {
        this.aiGateway = aiGateway;
        this.objectMapper = objectMapper;
    }

    public List<String> extractSkills(UUID tenantId, String text) {
        try {
            LlmResponse response = aiGateway.complete(
                    tenantId,
                    LlmRequest.of("skill_extraction", PromptTemplates.SKILL_EXTRACTION_SYSTEM, text));
            return parseSkills(response.content());
        } catch (Exception ex) {
            return fallbackExtract(text);
        }
    }

    private List<String> parseSkills(String content) throws Exception {
        String json = content.trim();
        Matcher matcher = JSON_ARRAY.matcher(json);
        if (matcher.find()) {
            json = matcher.group();
        }
        List<String> parsed = objectMapper.readValue(json, new TypeReference<>() {
        });
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String skill : parsed) {
            if (skill != null && !skill.isBlank()) {
                unique.add(skill.trim());
            }
        }
        return new ArrayList<>(unique);
    }

    private List<String> fallbackExtract(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> found = new ArrayList<>();
        for (String keyword : FALLBACK_KEYWORDS) {
            if (lower.contains(keyword)) {
                found.add(capitalize(keyword));
            }
        }
        return found;
    }

    private static String capitalize(String value) {
        if (value.isBlank()) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }
}
