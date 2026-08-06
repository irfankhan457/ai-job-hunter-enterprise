package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterOptimizationRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterOptimization;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterOptimizationRepositoryAdapter implements CoverLetterOptimizationRepositoryPort {

    private final SpringDataCoverLetterOptimizationRepository repository;

    public CoverLetterOptimizationRepositoryAdapter(SpringDataCoverLetterOptimizationRepository repository) {
        this.repository = repository;
    }

    @Override
    public CoverLetterOptimization save(CoverLetterOptimization optimization) {
        return repository.save(optimization);
    }

    @Override
    public Optional<CoverLetterOptimization> findById(UUID tenantId, UUID optimizationId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(optimizationId, tenantId);
    }

    @Override
    public Optional<CoverLetterOptimization> findLatestByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findFirstByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public List<CoverLetterOptimization> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(tenantId, workspaceId);
    }

    @Override
    public Page<CoverLetterOptimization> pageByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId, pageable);
    }
}
