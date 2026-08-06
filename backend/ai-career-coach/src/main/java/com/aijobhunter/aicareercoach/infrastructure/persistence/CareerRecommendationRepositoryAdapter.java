package com.aijobhunter.aicareercoach.infrastructure.persistence;

import com.aijobhunter.aicareercoach.application.port.CareerRecommendationRepositoryPort;
import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class CareerRecommendationRepositoryAdapter implements CareerRecommendationRepositoryPort {

    private final SpringDataCareerRecommendationRepository repository;

    public CareerRecommendationRepositoryAdapter(SpringDataCareerRecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public CareerRecommendation save(CareerRecommendation recommendation) {
        return repository.save(recommendation);
    }

    @Override
    public Optional<CareerRecommendation> findById(UUID tenantId, UUID workspaceId, UUID recommendationId) {
        return repository.findByIdAndTenantIdAndWorkspaceIdAndDeletedAtIsNull(
                recommendationId, tenantId, workspaceId);
    }

    @Override
    public List<CareerRecommendation> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, workspaceId);
    }
}
