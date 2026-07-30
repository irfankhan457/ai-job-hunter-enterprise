package com.aijobhunter.aiplatform.domain;

public final class AIUsage {

    private final int promptTokens;
    private final int completionTokens;
    private final int totalTokens;
    private final double estimatedCostUsd;

    public AIUsage(int promptTokens, int completionTokens, double estimatedCostUsd) {
        this.promptTokens = Math.max(0, promptTokens);
        this.completionTokens = Math.max(0, completionTokens);
        this.totalTokens = this.promptTokens + this.completionTokens;
        this.estimatedCostUsd = Math.max(0, estimatedCostUsd);
    }

    public static AIUsage of(int promptTokens, int completionTokens) {
        return new AIUsage(promptTokens, completionTokens, 0);
    }

    public static AIUsage empty() {
        return new AIUsage(0, 0, 0);
    }

    public int promptTokens() {
        return promptTokens;
    }

    public int completionTokens() {
        return completionTokens;
    }

    public int totalTokens() {
        return totalTokens;
    }

    public double estimatedCostUsd() {
        return estimatedCostUsd;
    }

    public AIUsage withCost(double costUsd) {
        return new AIUsage(promptTokens, completionTokens, costUsd);
    }
}
