package com.aijobhunter.candidateintelligence.config;

import com.aijobhunter.candidateintelligence.application.mapper.IntelligenceReportMapper;
import com.aijobhunter.candidateintelligence.application.pipeline.CandidateAnalysisEngine;
import com.aijobhunter.candidateintelligence.application.service.CandidateIntelligenceApplicationService;
import com.aijobhunter.candidateintelligence.infrastructure.ai.AiPlatformIntelligenceAdapter;
import com.aijobhunter.candidateintelligence.infrastructure.persistence.AnalysisRepositoryAdapter;
import com.aijobhunter.candidateintelligence.infrastructure.profile.ProfileIntelligenceQueryAdapter;
import com.aijobhunter.candidateintelligence.infrastructure.web.CandidateIntelligenceController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        CandidateIntelligenceApplicationService.class,
        CandidateAnalysisEngine.class,
        IntelligenceReportMapper.class,
        ProfileIntelligenceQueryAdapter.class,
        AiPlatformIntelligenceAdapter.class,
        AnalysisRepositoryAdapter.class,
        CandidateIntelligenceController.class
})
public class CandidateIntelligenceConfiguration {
}
