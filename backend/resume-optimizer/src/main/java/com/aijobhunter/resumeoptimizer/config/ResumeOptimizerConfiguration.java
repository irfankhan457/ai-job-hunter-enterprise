package com.aijobhunter.resumeoptimizer.config;

import com.aijobhunter.resumeoptimizer.application.mapper.ResumeOptimizerMapper;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeOptimizationEngine;
import com.aijobhunter.resumeoptimizer.application.pipeline.ResumeScoreEngine;
import com.aijobhunter.resumeoptimizer.application.service.ResumeOptimizerApplicationService;
import com.aijobhunter.resumeoptimizer.infrastructure.ai.AiPlatformResumeOptimizerAdapter;
import com.aijobhunter.resumeoptimizer.infrastructure.export.ResumeExportAdapter;
import com.aijobhunter.resumeoptimizer.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.resumeoptimizer.infrastructure.persistence.OptimizationRepositoryAdapter;
import com.aijobhunter.resumeoptimizer.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.resumeoptimizer.infrastructure.web.ResumeOptimizerController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        ResumeOptimizerApplicationService.class,
        ResumeOptimizationEngine.class,
        ResumeScoreEngine.class,
        ResumeOptimizerMapper.class,
        ProfileIntelligenceQueryAdapter.class,
        JobIntelligenceQueryAdapter.class,
        AiPlatformResumeOptimizerAdapter.class,
        ResumeExportAdapter.class,
        OptimizationRepositoryAdapter.class,
        ResumeOptimizerController.class
})
public class ResumeOptimizerConfiguration {
}
