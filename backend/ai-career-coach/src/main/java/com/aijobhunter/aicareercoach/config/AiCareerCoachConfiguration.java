package com.aijobhunter.aicareercoach.config;

import com.aijobhunter.aicareercoach.application.mapper.CareerCoachMapper;
import com.aijobhunter.aicareercoach.application.pipeline.CareerCoachingEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerGoalEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerProgressEngine;
import com.aijobhunter.aicareercoach.application.pipeline.CareerRoadmapEngine;
import com.aijobhunter.aicareercoach.application.service.CareerCoachApplicationService;
import com.aijobhunter.aicareercoach.infrastructure.ai.CareerCoachAIAdapter;
import com.aijobhunter.aicareercoach.infrastructure.ai.CareerCoachPromptFactory;
import com.aijobhunter.aicareercoach.infrastructure.analytics.AnalyticsDashboardQueryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.candidate.CandidateIntelligenceQueryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.interview.InterviewIntelligenceQueryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerActionItemRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerAiAuditRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerCoachWorkspaceRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerGoalRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerMilestoneRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerProgressRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerRecommendationRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.persistence.CareerRoadmapRepositoryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.aicareercoach.infrastructure.web.CareerCoachController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Component scan for AI Career Coach (Parts 1–5): persistence, application, engines, ACL, AI, REST.
 */
@Configuration
@ComponentScan(basePackageClasses = {
    CareerCoachWorkspaceRepositoryAdapter.class,
    CareerGoalRepositoryAdapter.class,
    CareerRoadmapRepositoryAdapter.class,
    CareerMilestoneRepositoryAdapter.class,
    CareerRecommendationRepositoryAdapter.class,
    CareerActionItemRepositoryAdapter.class,
    CareerProgressRepositoryAdapter.class,
    CareerAiAuditRepositoryAdapter.class,
    CareerCoachApplicationService.class,
    CareerCoachMapper.class,
    CareerCoachingEngine.class,
    CareerRoadmapEngine.class,
    CareerGoalEngine.class,
    CareerProgressEngine.class,
    ProfileIntelligenceQueryAdapter.class,
    CandidateIntelligenceQueryAdapter.class,
    JobIntelligenceQueryAdapter.class,
    InterviewIntelligenceQueryAdapter.class,
    AnalyticsDashboardQueryAdapter.class,
    CareerCoachPromptFactory.class,
    CareerCoachAIAdapter.class,
    CareerCoachController.class
})
public class AiCareerCoachConfiguration {
}
