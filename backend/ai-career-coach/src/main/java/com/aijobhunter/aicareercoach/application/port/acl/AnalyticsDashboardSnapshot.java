package com.aijobhunter.aicareercoach.application.port.acl;

/** Local ACL snapshot — Analytics Dashboard productivity/success signals. */
public record AnalyticsDashboardSnapshot(
        long activePipeline,
        double successRate,
        double offerRatio,
        double productivityScore) {
}
