package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.coverletterintelligence.application.port.CoverLetterVersionRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterVersion;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterVersionRepositoryAdapter implements CoverLetterVersionRepositoryPort {

    private final SpringDataCoverLetterVersionRepository repository;

    public CoverLetterVersionRepositoryAdapter(SpringDataCoverLetterVersionRepository repository) {
        this.repository = repository;
    }

    @Override
    public CoverLetterVersion save(CoverLetterVersion version) {
        try {
            return repository.save(version);
        } catch (DataIntegrityViolationException | ObjectOptimisticLockingFailureException e) {
            throw ApiException.conflict(
                    "Version conflict: concurrent update or duplicate version number for workspace");
        }
    }

    @Override
    public Optional<CoverLetterVersion> findById(UUID tenantId, UUID versionId) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(versionId, tenantId);
    }

    @Override
    public List<CoverLetterVersion> listByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByVersionNumberDesc(
                tenantId, workspaceId);
    }

    @Override
    public Page<CoverLetterVersion> pageByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable) {
        return repository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId, pageable);
    }

    @Override
    public Page<CoverLetterVersion> pageGeneratedByWorkspace(UUID tenantId, UUID workspaceId, Pageable pageable) {
        return repository.findByTenantIdAndWorkspaceIdAndSourceIgnoreCaseAndDeletedAtIsNull(
                tenantId, workspaceId, "AI", pageable);
    }

    @Override
    public Optional<CoverLetterVersion> findByWorkspaceAndNumber(
            UUID tenantId, UUID workspaceId, int versionNumber) {
        return repository.findByTenantIdAndWorkspaceIdAndVersionNumberAndDeletedAtIsNull(
                tenantId, workspaceId, versionNumber);
    }

    @Override
    public long countByWorkspace(UUID tenantId, UUID workspaceId) {
        return repository.countByTenantIdAndWorkspaceIdAndDeletedAtIsNull(tenantId, workspaceId);
    }

    @Override
    public long countAllVersionsForOwner(UUID tenantId, UUID ownerUserId) {
        return repository.countAllVersionsForOwner(tenantId, ownerUserId);
    }
}
