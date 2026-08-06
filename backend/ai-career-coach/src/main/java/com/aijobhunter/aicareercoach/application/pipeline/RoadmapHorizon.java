package com.aijobhunter.aicareercoach.application.pipeline;

/** Supported deterministic roadmap horizons. */
public enum RoadmapHorizon {
    THIRTY_DAYS(30, "30-Day Roadmap"),
    NINETY_DAYS(90, "90-Day Roadmap"),
    SIX_MONTHS(180, "6-Month Roadmap"),
    TWELVE_MONTHS(365, "12-Month Roadmap");

    private final int days;
    private final String displayTitle;

    RoadmapHorizon(int days, String displayTitle) {
        this.days = days;
        this.displayTitle = displayTitle;
    }

    public int days() {
        return days;
    }

    public String displayTitle() {
        return displayTitle;
    }
}
