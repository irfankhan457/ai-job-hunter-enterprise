package com.aijobhunter.jobintelligence.config;

import com.aijobhunter.jobintelligence.application.mapper.JobIntelligenceMapper;
import com.aijobhunter.jobintelligence.application.pipeline.JobMatchEngine;
import com.aijobhunter.jobintelligence.application.pipeline.JobNormalizationEngine;
import com.aijobhunter.jobintelligence.application.service.JobIntelligenceApplicationService;
import com.aijobhunter.jobintelligence.infrastructure.ai.AiPlatformJobIntelligenceAdapter;
import com.aijobhunter.jobintelligence.infrastructure.persistence.JobRepositoryAdapter;
import com.aijobhunter.jobintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.jobintelligence.infrastructure.web.JobIntelligenceController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        JobIntelligenceApplicationService.class,
        JobNormalizationEngine.class,
        JobMatchEngine.class,
        JobIntelligenceMapper.class,
        ProfileIntelligenceQueryAdapter.class,
        AiPlatformJobIntelligenceAdapter.class,
        JobRepositoryAdapter.class,
        JobIntelligenceController.class
})
public class JobIntelligenceConfiguration {
}
