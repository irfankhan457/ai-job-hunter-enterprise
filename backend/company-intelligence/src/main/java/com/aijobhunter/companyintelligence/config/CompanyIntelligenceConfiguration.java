package com.aijobhunter.companyintelligence.config;

import com.aijobhunter.companyintelligence.application.mapper.CompanyIntelligenceMapper;
import com.aijobhunter.companyintelligence.application.service.CompanyIntelligenceApplicationService;
import com.aijobhunter.companyintelligence.infrastructure.ai.AiPlatformCompanyIntelligenceAdapter;
import com.aijobhunter.companyintelligence.infrastructure.application.ApplicationManagementQueryAdapter;
import com.aijobhunter.companyintelligence.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.companyintelligence.infrastructure.persistence.CompanyRepositoryAdapter;
import com.aijobhunter.companyintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.companyintelligence.infrastructure.web.CompanyIntelligenceController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
    CompanyIntelligenceApplicationService.class,
    CompanyIntelligenceMapper.class,
    ProfileIntelligenceQueryAdapter.class,
    JobIntelligenceQueryAdapter.class,
    ApplicationManagementQueryAdapter.class,
    AiPlatformCompanyIntelligenceAdapter.class,
    CompanyRepositoryAdapter.class,
    CompanyIntelligenceController.class
})
public class CompanyIntelligenceConfiguration {
}
