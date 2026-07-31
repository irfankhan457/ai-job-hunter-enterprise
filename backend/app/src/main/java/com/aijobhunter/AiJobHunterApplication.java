package com.aijobhunter;

import com.aijobhunter.ai.config.AiProperties;
import com.aijobhunter.identity.security.JwtProperties;
import com.aijobhunter.interviewintelligence.config.InterviewIntelligenceProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Composition root. Explicit JPA scan covers Gen-1 + Gen-2 modules so module-local
 * {@code @EnableJpaRepositories} fragments do not suppress identity/profile/jobs repositories.
 */
@SpringBootApplication(scanBasePackages = "com.aijobhunter")
@EntityScan(basePackages = "com.aijobhunter")
@EnableJpaRepositories(basePackages = "com.aijobhunter")
@EnableConfigurationProperties({JwtProperties.class, AiProperties.class, InterviewIntelligenceProperties.class})
@EnableAsync
@EnableScheduling
public class AiJobHunterApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiJobHunterApplication.class, args);
    }
}
