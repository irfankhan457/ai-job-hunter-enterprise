package com.aijobhunter.coverletterintelligence.application.port;

import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterFeedback;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterGeneration;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterTemplate;
import com.aijobhunter.coverletterintelligence.domain.model.CoverLetterWorkspace;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CoverLetterRepositoryPort {

    CoverLetterWorkspace saveWorkspace(CoverLetterWorkspace workspace);

    Optional<CoverLetterWorkspace> findWorkspaceById(UUID tenantId, UUID workspaceId);

    List<CoverLetterWorkspace> listWorkspacesByOwner(UUID tenantId, UUID ownerUserId);

    Page<CoverLetterWorkspace> pageWorkspacesByOwner(UUID tenantId, UUID ownerUserId, Pageable pageable);

    Optional<CoverLetterWorkspace> findByProfileAndJob(
            UUID tenantId, UUID ownerUserId, UUID profileId, UUID jobId);

    CoverLetterTemplate saveTemplate(CoverLetterTemplate template);

    Optional<CoverLetterTemplate> findTemplateById(UUID tenantId, UUID templateId);

    List<CoverLetterTemplate> listTemplates(UUID tenantId, UUID ownerUserId);

    CoverLetterFeedback saveFeedback(CoverLetterFeedback feedback);

    List<CoverLetterFeedback> listFeedbackByWorkspace(UUID tenantId, UUID workspaceId);

    CoverLetterGeneration saveGeneration(CoverLetterGeneration generation);

    Optional<CoverLetterGeneration> findGenerationById(UUID tenantId, UUID generationId);

    List<CoverLetterGeneration> listGenerationsByWorkspace(UUID tenantId, UUID workspaceId);
}
