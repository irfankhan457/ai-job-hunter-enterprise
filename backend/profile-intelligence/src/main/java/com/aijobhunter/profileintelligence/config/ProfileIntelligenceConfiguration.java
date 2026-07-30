package com.aijobhunter.profileintelligence.config;

import com.aijobhunter.profileintelligence.application.mapper.ProfileMapper;
import com.aijobhunter.profileintelligence.application.service.CandidateProfileApplicationService;
import com.aijobhunter.profileintelligence.infrastructure.persistence.CandidateProfileRepositoryAdapter;
import com.aijobhunter.profileintelligence.infrastructure.web.ProfileIntelligenceController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the profile-intelligence bounded context.
 * Component scan is limited to production packages (avoids picking up test {@code @SpringBootConfiguration}s).
 */
@Configuration
@ComponentScan(basePackageClasses = {
        CandidateProfileApplicationService.class,
        ProfileMapper.class,
        CandidateProfileRepositoryAdapter.class,
        ProfileIntelligenceController.class
})
public class ProfileIntelligenceConfiguration {
}
