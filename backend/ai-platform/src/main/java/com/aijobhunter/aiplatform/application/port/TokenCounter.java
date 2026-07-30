package com.aijobhunter.aiplatform.application.port;

public interface TokenCounter {

    /** Approximate token count for billing/guards (deterministic heuristic). */
    int count(String text);
}
