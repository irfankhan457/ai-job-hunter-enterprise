package com.aijobhunter.aiplatform.config;

import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Non-secret configuration. API keys must come from environment variables only.
 */
@ConfigurationProperties(prefix = "app.ai-platform")
public class AIPlatformProperties {

    /** Comma/list of provider ids to enable: openai,gemini,claude,ollama,stub */
    private List<String> providers = new ArrayList<>(List.of("openai", "gemini", "claude", "ollama", "stub"));

    private String defaultProvider = "stub";

    private List<String> failoverOrder = new ArrayList<>(List.of("openai", "gemini", "claude", "ollama", "stub"));

    public List<String> getProviders() {
        return providers;
    }

    public void setProviders(List<String> providers) {
        this.providers = providers;
    }

    public String getDefaultProvider() {
        return defaultProvider;
    }

    public void setDefaultProvider(String defaultProvider) {
        this.defaultProvider = defaultProvider;
    }

    public List<String> getFailoverOrder() {
        return failoverOrder;
    }

    public void setFailoverOrder(List<String> failoverOrder) {
        this.failoverOrder = failoverOrder;
    }
}
