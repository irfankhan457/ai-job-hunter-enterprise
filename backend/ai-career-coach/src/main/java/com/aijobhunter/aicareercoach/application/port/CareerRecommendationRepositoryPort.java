package com.aijobhunter.aicareercoach.application.port;

import com.aijobhunter.aicareercoach.domain.model.CareerRecommendation;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CareerRecommendationRepositoryPort {

    CareerRecommendation save(CareerRecommendation recommendation);

    Optional<CareerRecommendation> findById(UUID tenantId, UUID workspaceId, UUID recommendationId);

    List<CareerRecommendation> listByWorkspace(UUID tenantId, UUID workspaceId);
}
