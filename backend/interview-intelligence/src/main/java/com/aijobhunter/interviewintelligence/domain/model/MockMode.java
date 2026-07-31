package com.aijobhunter.interviewintelligence.domain.model;

public enum MockMode {
    QUICK(5),
    STANDARD(10),
    DEEP(15);

    private final int defaultQuestionCount;

    MockMode(int defaultQuestionCount) {
        this.defaultQuestionCount = defaultQuestionCount;
    }

    public int defaultQuestionCount() {
        return defaultQuestionCount;
    }
}
