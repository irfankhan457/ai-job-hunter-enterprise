package com.aijobhunter.aiplatform.domain.provider;

import com.aijobhunter.aiplatform.domain.AIProviderCapabilities;
import com.aijobhunter.aiplatform.domain.AIProviderConfiguration;
import com.aijobhunter.aiplatform.domain.AIProviderId;

/**
 * Root provider contract. Feature modules must depend on this platform only for LLM I/O.
 */
public interface AIProvider {

    AIProviderId id();

    AIProviderCapabilities capabilities();

    AIProviderConfiguration configuration();

    /** Configuration present and credentials resolvable (when required). */
    boolean isAvailable();
}
