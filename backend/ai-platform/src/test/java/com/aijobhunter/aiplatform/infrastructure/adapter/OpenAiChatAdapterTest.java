package com.aijobhunter.aiplatform.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.infrastructure.cost.SimpleCostCalculator;
import com.aijobhunter.aiplatform.infrastructure.http.HttpTransport;
import com.aijobhunter.aiplatform.infrastructure.token.SimpleTokenCounter;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OpenAiChatAdapterTest {

    @Test
    void parsesOpenAiResponse() {
        System.setProperty("OPENAI_API_KEY", "test-key-not-real");
        HttpTransport transport = (url, headers, jsonBody, timeout) -> new HttpTransport.HttpResult(
                200,
                """
                {
                  "model": "gpt-4o-mini",
                  "choices": [{"message": {"role": "assistant", "content": "hello world"}}],
                  "usage": {"prompt_tokens": 10, "completion_tokens": 2}
                }
                """);
        OpenAiChatAdapter adapter = new OpenAiChatAdapter(
                OpenAiChatAdapter.defaultConfig(),
                transport,
                new ObjectMapper(),
                new SimpleTokenCounter(),
                new SimpleCostCalculator());
        assertTrue(adapter.isAvailable());
        var response = adapter.chat(AIRequest.builder().userPrompt("hi").build());
        assertEquals("hello world", response.content());
        assertEquals(12, response.usage().totalTokens());
        System.clearProperty("OPENAI_API_KEY");
    }

    @Test
    void mapsUnauthorized() {
        System.setProperty("OPENAI_API_KEY", "bad");
        HttpTransport transport =
                (url, headers, jsonBody, timeout) -> new HttpTransport.HttpResult(401, "{\"error\":\"no\"}");
        OpenAiChatAdapter adapter = new OpenAiChatAdapter(
                OpenAiChatAdapter.defaultConfig(),
                transport,
                new ObjectMapper(),
                new SimpleTokenCounter(),
                new SimpleCostCalculator());
        try {
            adapter.chat(AIRequest.builder().userPrompt("x").build());
        } catch (Exception e) {
            assertTrue(e.getMessage().toLowerCase().contains("api key") || e.getMessage().contains("openai"));
        }
        System.clearProperty("OPENAI_API_KEY");
    }
}
