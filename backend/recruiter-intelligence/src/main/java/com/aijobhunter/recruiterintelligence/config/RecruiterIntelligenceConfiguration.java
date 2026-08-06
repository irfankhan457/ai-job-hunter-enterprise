package com.aijobhunter.recruiterintelligence.config;

import com.aijobhunter.recruiterintelligence.application.mapper.RecruiterIntelligenceMapper;
import com.aijobhunter.recruiterintelligence.application.service.RecruiterIntelligenceApplicationService;
import com.aijobhunter.recruiterintelligence.infrastructure.ai.AiPlatformRecruiterIntelligenceAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.application.ApplicationManagementQueryAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.company.CompanyIntelligenceQueryAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.persistence.RecruiterRepositoryAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.recruiterintelligence.infrastructure.web.RecruiterIntelligenceController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
    RecruiterIntelligenceApplicationService.class,
    RecruiterIntelligenceMapper.class,
    CompanyIntelligenceQueryAdapter.class,
    ProfileIntelligenceQueryAdapter.class,
    ApplicationManagementQueryAdapter.class,
    AiPlatformRecruiterIntelligenceAdapter.class,
    RecruiterRepositoryAdapter.class,
    RecruiterIntelligenceController.class
})
public class RecruiterIntelligenceConfiguration {
}
