package com.aijobhunter.coverletterintelligence.config;

import com.aijobhunter.coverletterintelligence.application.mapper.CoverLetterMapper;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterGenerationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterOptimizationEngine;
import com.aijobhunter.coverletterintelligence.application.pipeline.CoverLetterReviewEngine;
import com.aijobhunter.coverletterintelligence.application.service.CoverLetterApplicationService;
import com.aijobhunter.coverletterintelligence.infrastructure.ai.CoverLetterAIAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.ai.CoverLetterPromptFactory;
import com.aijobhunter.coverletterintelligence.infrastructure.application.ApplicationManagementQueryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.company.CompanyIntelligenceQueryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterAuditRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterIdempotencyRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterOptimizationRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterRetentionRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterReviewRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.persistence.CoverLetterVersionRepositoryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.coverletterintelligence.infrastructure.web.CoverLetterController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Component scan for Cover Letter Intelligence (Parts 1–5 + 16.5.1 remediation).
 */
@Configuration
@ComponentScan(basePackageClasses = {
    CoverLetterRepositoryAdapter.class,
    CoverLetterVersionRepositoryAdapter.class,
    CoverLetterAuditRepositoryAdapter.class,
    CoverLetterOptimizationRepositoryAdapter.class,
    CoverLetterReviewRepositoryAdapter.class,
    CoverLetterIdempotencyRepositoryAdapter.class,
    CoverLetterRetentionRepositoryAdapter.class,
    CoverLetterApplicationService.class,
    CoverLetterMapper.class,
    CoverLetterGenerationEngine.class,
    CoverLetterOptimizationEngine.class,
    CoverLetterReviewEngine.class,
    CoverLetterPromptFactory.class,
    CoverLetterAIAdapter.class,
    ProfileIntelligenceQueryAdapter.class,
    JobIntelligenceQueryAdapter.class,
    CompanyIntelligenceQueryAdapter.class,
    ApplicationManagementQueryAdapter.class,
    CoverLetterController.class
})
public class CoverLetterIntelligenceConfiguration {
}
