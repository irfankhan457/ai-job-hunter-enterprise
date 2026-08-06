package com.aijobhunter.coverletterintelligence.infrastructure.persistence;

import com.aijobhunter.coverletterintelligence.application.port.CoverLetterRepositoryPort;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterFeedback;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
public class CoverLetterRepositoryAdapter implements CoverLetterRepositoryPort {

    private final SpringDataCoverLetterWorkspaceRepository workspaceRepository;
    private final SpringDataCoverLetterTemplateRepository templateRepository;
    private final SpringDataCoverLetterFeedbackRepository feedbackRepository;
    private final SpringDataCoverLetterGenerationRepository generationRepository;

    public CoverLetterRepositoryAdapter(
            SpringDataCoverLetterWorkspaceRepository workspaceRepository,
            SpringDataCoverLetterTemplateRepository templateRepository,
            SpringDataCoverLetterFeedbackRepository feedbackRepository,
            SpringDataCoverLetterGenerationRepository generationRepository) {
        this.workspaceRepository = workspaceRepository;
        this.templateRepository = templateRepository;
        this.feedbackRepository = feedbackRepository;
        this.generationRepository = generationRepository;
    }

    @Override
    public CoverLetterWorkspace saveWorkspace(CoverLetterWorkspace workspace) {
        return workspaceRepository.save(workspace);
    }

    @Override
    public Optional<CoverLetterWorkspace> findWorkspaceById(UUID tenantId, UUID workspaceId) {
        return workspaceRepository.findByIdAndTenantIdAndDeletedAtIsNull(workspaceId, tenantId);
    }

    @Override
    public List<CoverLetterWorkspace> listWorkspacesByOwner(UUID tenantId, UUID ownerUserId) {
        return workspaceRepository.findByTenantIdAndOwnerUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
                tenantId, ownerUserId);
    }

    @Override
    public Page<CoverLetterWorkspace> pageWorkspacesByOwner(UUID tenantId, UUID ownerUserId, Pageable pageable) {
        return workspaceRepository.findByTenantIdAndOwnerUserIdAndDeletedAtIsNull(tenantId, ownerUserId, pageable);
    }

    @Override
    public Optional<CoverLetterWorkspace> findByProfileAndJob(
            UUID tenantId, UUID ownerUserId, UUID profileId, UUID jobId) {
        return workspaceRepository
                .findFirstByTenantIdAndOwnerUserIdAndProfileIdAndJobIdAndDeletedAtIsNullOrderByUpdatedAtDesc(
                        tenantId, ownerUserId, profileId, jobId);
    }

    @Override
    public CoverLetterTemplate saveTemplate(CoverLetterTemplate template) {
        return templateRepository.save(template);
    }

    @Override
    public Optional<CoverLetterTemplate> findTemplateById(UUID tenantId, UUID templateId) {
        return templateRepository.findByIdAndTenantIdAndDeletedAtIsNull(templateId, tenantId);
    }

    @Override
    public List<CoverLetterTemplate> listTemplates(UUID tenantId, UUID ownerUserId) {
        return templateRepository.findByTenantIdAndDeletedAtIsNullOrderByNameAsc(tenantId).stream()
                .filter(t -> t.isSystemTemplate()
                        || (ownerUserId != null && ownerUserId.equals(t.getOwnerUserId())))
                .toList();
    }

    @Override
    public CoverLetterFeedback saveFeedback(CoverLetterFeedback feedback) {
        return feedbackRepository.save(feedback);
    }

    @Override
    public List<CoverLetterFeedback> listFeedbackByWorkspace(UUID tenantId, UUID workspaceId) {
        return feedbackRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }

    @Override
    public CoverLetterGeneration saveGeneration(CoverLetterGeneration generation) {
        return generationRepository.save(generation);
    }

    @Override
    public Optional<CoverLetterGeneration> findGenerationById(UUID tenantId, UUID generationId) {
        return generationRepository.findByIdAndTenantIdAndDeletedAtIsNull(generationId, tenantId);
    }

    @Override
    public List<CoverLetterGeneration> listGenerationsByWorkspace(UUID tenantId, UUID workspaceId) {
        return generationRepository.findByTenantIdAndWorkspaceIdAndDeletedAtIsNullOrderByCreatedAtDesc(
                tenantId, workspaceId);
    }
}
