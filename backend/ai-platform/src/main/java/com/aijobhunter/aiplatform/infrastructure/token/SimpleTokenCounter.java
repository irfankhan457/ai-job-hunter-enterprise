package com.aijobhunter.aiplatform.infrastructure.token;

import com.aijobhunter.aiplatform.application.port.TokenCounter;
import org.springframework.stereotype.Component;

/**
 * Deterministic approximation: ~4 characters per token for Latin text.
 */
@Component
public class SimpleTokenCounter implements TokenCounter {

    @Override
    public int count(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(text.length() / 4.0));
    }
}
