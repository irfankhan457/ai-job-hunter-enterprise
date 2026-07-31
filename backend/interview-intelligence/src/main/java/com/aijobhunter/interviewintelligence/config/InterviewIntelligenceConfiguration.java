package com.aijobhunter.interviewintelligence.config;

import com.aijobhunter.interviewintelligence.application.mapper.InterviewIntelligenceMapper;
import com.aijobhunter.interviewintelligence.application.pipeline.DeterministicQuestionEngine;
import com.aijobhunter.interviewintelligence.application.pipeline.InterviewQuestionCatalog;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.InterviewIntelligenceMaintenanceService;
import com.aijobhunter.interviewintelligence.application.service.LearningIntelligenceApplicationService;
import com.aijobhunter.interviewintelligence.application.service.MockInterviewApplicationService;
import com.aijobhunter.interviewintelligence.infrastructure.ai.AiPlatformInterviewAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.jobs.InterviewIntelligenceScheduledJobs;
import com.aijobhunter.interviewintelligence.infrastructure.metrics.InMemoryInterviewIntelligenceMetrics;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewAiAuditRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.InterviewPrepRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.persistence.MockInterviewRepositoryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.interviewintelligence.infrastructure.web.InterviewIntelligenceController;
import com.aijobhunter.interviewintelligence.infrastructure.web.LearningIntelligenceController;
import com.aijobhunter.interviewintelligence.infrastructure.web.MockInterviewController;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Composition fragment for Interview Intelligence (domain, persistence, application, REST, jobs).
 */
@Configuration
@EnableConfigurationProperties(InterviewIntelligenceProperties.class)
@ComponentScan(basePackageClasses = {
        InterviewPrepRepositoryAdapter.class,
        MockInterviewRepositoryAdapter.class,
        InterviewAiAuditRepositoryAdapter.class,
        InterviewIntelligenceApplicationService.class,
        MockInterviewApplicationService.class,
        LearningIntelligenceApplicationService.class,
        InterviewIntelligenceMaintenanceService.class,
        InterviewIntelligenceMapper.class,
        InterviewQuestionCatalog.class,
        DeterministicQuestionEngine.class,
        AiPlatformInterviewAdapter.class,
        ProfileIntelligenceQueryAdapter.class,
        JobIntelligenceQueryAdapter.class,
        InterviewIntelligenceController.class,
        MockInterviewController.class,
        LearningIntelligenceController.class,
        InMemoryInterviewIntelligenceMetrics.class,
        InterviewIntelligenceScheduledJobs.class,
        com.aijobhunter.interviewintelligence.infrastructure.jobs.DbSchedulerLockAdapter.class
})
public class InterviewIntelligenceConfiguration {
}
