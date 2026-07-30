package com.aijobhunter.ai.gateway;

import com.aijobhunter.ai.config.AiProperties;
import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.error.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Driven adapter: Spring AI ChatClient over OpenAI-compatible xAI API.
 */
@Component
@ConditionalOnBean(ChatClient.class)
public class SpringAiLlmProvider implements LlmProvider {

    private static final Logger log = LoggerFactory.getLogger(SpringAiLlmProvider.class);

    private final ChatClient chatClient;
    private final AiProperties properties;

    public SpringAiLlmProvider(ChatClient chatClient, AiProperties properties) {
        this.chatClient = chatClient;
        this.properties = properties;
    }

    @Override
    public String id() {
        return "spring-ai-xai";
    }

    @Override
    public LlmResponse complete(LlmRequest request) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new ApiException(
                    ErrorCode.AI_PROVIDER_ERROR,
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "XAI_API_KEY / spring.ai.openai.api-key is not configured");
        }
        try {
            // Spring AI 2 ChatClientRequestSpec.options(...) accepts a ChatOptions.Builder
            ChatOptions.Builder<?> options = ChatOptions.builder()
                    .model(properties.getModel())
                    .temperature(request.temperature());
            if (request.maxTokens() != null) {
                options.maxTokens(request.maxTokens());
            }

            ChatResponse response = chatClient.prompt()
                    .system(request.systemPrompt())
                    .user(request.userPrompt())
                    .options(options)
                    .call()
                    .chatResponse();

            if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
                throw new ApiException(
                        ErrorCode.AI_PROVIDER_ERROR,
                        HttpStatus.BAD_GATEWAY,
                        "Spring AI returned empty chat response");
            }

            String content = extractText(response);
            if (content == null || content.isBlank()) {
                throw new ApiException(
                        ErrorCode.AI_PROVIDER_ERROR,
                        HttpStatus.BAD_GATEWAY,
                        "Spring AI returned empty content");
            }

            int promptTokens = 0;
            int completionTokens = 0;
            if (response.getMetadata() != null && response.getMetadata().getUsage() != null) {
                Usage usage = response.getMetadata().getUsage();
                if (usage.getPromptTokens() != null) {
                    promptTokens = usage.getPromptTokens();
                }
                if (usage.getCompletionTokens() != null) {
                    completionTokens = usage.getCompletionTokens();
                }
            }

            String model = properties.getModel();
            if (response.getMetadata() != null && response.getMetadata().getModel() != null) {
                model = response.getMetadata().getModel();
            }

            return new LlmResponse(content.trim(), model, promptTokens, completionTokens, id());
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Spring AI chat completion failed: {}", ex.getMessage(), ex);
            throw new ApiException(
                    ErrorCode.AI_PROVIDER_ERROR,
                    HttpStatus.BAD_GATEWAY,
                    "AI provider request failed: " + ex.getMessage());
        }
    }

    private static String extractText(ChatResponse response) {
        var output = response.getResult().getOutput();
        try {
            return output.getText();
        } catch (Exception ignored) {
            return String.valueOf(output);
        }
    }
}
