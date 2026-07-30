package com.aijobhunter.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Hexagonal wiring for Spring AI ChatClient (OpenAI-compatible transport, xAI endpoint).
 */
@Configuration
public class SpringAiChatConfig {

    @Bean
    @ConditionalOnBean(ChatModel.class)
    ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
