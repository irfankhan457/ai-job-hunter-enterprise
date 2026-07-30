package com.aijobhunter.applicationmanagement.config;

import com.aijobhunter.applicationmanagement.application.mapper.ApplicationMapper;
import com.aijobhunter.applicationmanagement.application.service.ApplicationManagementApplicationService;
import com.aijobhunter.applicationmanagement.application.workflow.ApplicationStatusWorkflow;
import com.aijobhunter.applicationmanagement.infrastructure.job.JobIntelligenceQueryAdapter;
import com.aijobhunter.applicationmanagement.infrastructure.optimizer.ResumeOptimizerQueryAdapter;
import com.aijobhunter.applicationmanagement.infrastructure.persistence.ApplicationRepositoryAdapter;
import com.aijobhunter.applicationmanagement.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.applicationmanagement.infrastructure.web.ApplicationManagementController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        ApplicationManagementApplicationService.class,
        ApplicationStatusWorkflow.class,
        ApplicationMapper.class,
        ProfileIntelligenceQueryAdapter.class,
        JobIntelligenceQueryAdapter.class,
        ResumeOptimizerQueryAdapter.class,
        ApplicationRepositoryAdapter.class,
        ApplicationManagementController.class
})
public class ApplicationManagementConfiguration {
}
