package com.aijobhunter.analyticsdashboard.config;

import com.aijobhunter.analyticsdashboard.application.service.AnalyticsDashboardApplicationService;
import com.aijobhunter.analyticsdashboard.infrastructure.application.ApplicationManagementAnalyticsAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.company.CompanyIntelligenceAnalyticsAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.interview.InterviewIntelligenceAnalyticsAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.job.JobIntelligenceAnalyticsAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.persistence.DashboardSnapshotRepositoryAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.recruiter.RecruiterIntelligenceAnalyticsAdapter;
import com.aijobhunter.analyticsdashboard.infrastructure.web.AnalyticsDashboardController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
    AnalyticsDashboardApplicationService.class,
    ProfileIntelligenceQueryAdapter.class,
    JobIntelligenceAnalyticsAdapter.class,
    ApplicationManagementAnalyticsAdapter.class,
    InterviewIntelligenceAnalyticsAdapter.class,
    CompanyIntelligenceAnalyticsAdapter.class,
    RecruiterIntelligenceAnalyticsAdapter.class,
    DashboardSnapshotRepositoryAdapter.class,
    AnalyticsDashboardController.class
})
public class AnalyticsDashboardConfiguration {
}
