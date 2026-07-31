package com.aijobhunter.interviewintelligence.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Operational knobs for Interview Intelligence (AI caps + background jobs).
 */
@ConfigurationProperties(prefix = "app.interview-intelligence")
public class InterviewIntelligenceProperties {

    private final Ai ai = new Ai();
    private final Jobs jobs = new Jobs();

    public Ai getAi() {
        return ai;
    }

    public Jobs getJobs() {
        return jobs;
    }

    public static class Ai {
        private String provider = "stub";
        private String failover = "openai,gemini,claude,ollama,stub";
        private int enrichTopK = 8;
        private int modelAnswerTopK = 5;

        public String getProvider() {
            return provider;
        }

        public void setProvider(String provider) {
            this.provider = provider;
        }

        public String getFailover() {
            return failover;
        }

        public void setFailover(String failover) {
            this.failover = failover;
        }

        public int getEnrichTopK() {
            return enrichTopK;
        }

        public void setEnrichTopK(int enrichTopK) {
            this.enrichTopK = enrichTopK;
        }

        public int getModelAnswerTopK() {
            return modelAnswerTopK;
        }

        public void setModelAnswerTopK(int modelAnswerTopK) {
            this.modelAnswerTopK = modelAnswerTopK;
        }
    }

    public static class Jobs {
        /** Master switch for II scheduled jobs. */
        private boolean enabled = true;
        /** Expire open mock sessions after this many hours of inactivity. */
        private int mockExpiryHours = 48;
        /** Max mock sessions to expire per tick. */
        private int mockExpiryBatchSize = 100;
        /** How many workspaces to refresh readiness for per tick. */
        private int readinessRefreshBatchSize = 25;
        /** Only refresh readiness if workspace updated within this many days. */
        private int readinessActiveDays = 14;
        /** How many workspaces to refresh learning plans for per tick. */
        private int learningRefreshBatchSize = 15;
        /** Refresh plans older than this many hours. */
        private int learningStaleHours = 72;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMockExpiryHours() {
            return mockExpiryHours;
        }

        public void setMockExpiryHours(int mockExpiryHours) {
            this.mockExpiryHours = mockExpiryHours;
        }

        public int getMockExpiryBatchSize() {
            return mockExpiryBatchSize;
        }

        public void setMockExpiryBatchSize(int mockExpiryBatchSize) {
            this.mockExpiryBatchSize = mockExpiryBatchSize;
        }

        public int getReadinessRefreshBatchSize() {
            return readinessRefreshBatchSize;
        }

        public void setReadinessRefreshBatchSize(int readinessRefreshBatchSize) {
            this.readinessRefreshBatchSize = readinessRefreshBatchSize;
        }

        public int getReadinessActiveDays() {
            return readinessActiveDays;
        }

        public void setReadinessActiveDays(int readinessActiveDays) {
            this.readinessActiveDays = readinessActiveDays;
        }

        public int getLearningRefreshBatchSize() {
            return learningRefreshBatchSize;
        }

        public void setLearningRefreshBatchSize(int learningRefreshBatchSize) {
            this.learningRefreshBatchSize = learningRefreshBatchSize;
        }

        public int getLearningStaleHours() {
            return learningStaleHours;
        }

        public void setLearningStaleHours(int learningStaleHours) {
            this.learningStaleHours = learningStaleHours;
        }
    }
}
