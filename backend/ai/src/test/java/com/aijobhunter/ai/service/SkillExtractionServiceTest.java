package com.aijobhunter.ai.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.aijobhunter.ai.gateway.AiGateway;
import com.aijobhunter.ai.gateway.LlmRequest;
import com.aijobhunter.ai.gateway.LlmResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SkillExtractionServiceTest {

    @Test
    void parsesJsonArrayFromLlm() {
        AiGateway gateway = mock(AiGateway.class);
        when(gateway.complete(eq(UUID.fromString("00000000-0000-0000-0000-000000000001")), any(LlmRequest.class)))
                .thenReturn(new LlmResponse("[\"Java\",\"Spring Boot\"]", "grok", 10, 5, "xai"));

        SkillExtractionService service = new SkillExtractionService(gateway, new ObjectMapper());
        List<String> skills = service.extractSkills(
                UUID.fromString("00000000-0000-0000-0000-000000000001"), "resume text");
        assertEquals(List.of("Java", "Spring Boot"), skills);
    }

    @Test
    void fallsBackToKeywordsWhenLlmFails() {
        AiGateway gateway = mock(AiGateway.class);
        when(gateway.complete(any(), any())).thenThrow(new RuntimeException("down"));

        SkillExtractionService service = new SkillExtractionService(gateway, new ObjectMapper());
        List<String> skills = service.extractSkills(UUID.randomUUID(), "Expert in Java and Kubernetes and Docker");
        assertTrue(skills.stream().anyMatch(s -> s.equalsIgnoreCase("Java") || s.toLowerCase().contains("java")));
        assertTrue(skills.stream().anyMatch(s -> s.toLowerCase().contains("kubernetes") || s.toLowerCase().contains("docker")));
    }
}
