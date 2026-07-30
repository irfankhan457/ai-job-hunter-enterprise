package com.aijobhunter.ai.web.dto;

import com.aijobhunter.ai.domain.DocumentStatus;
import com.aijobhunter.ai.domain.DocumentType;
import com.aijobhunter.ai.domain.GeneratedDocument;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.UUID;

public final class AiDtos {

    private AiDtos() {
    }

    public record GenerateDocumentRequest(
            @NotNull UUID profileId,
            UUID jobId,
            @NotBlank @Size(max = 50000) String profileContext,
            @NotBlank @Size(max = 50000) String jobContext,
            @Size(max = 2000) String instructions
    ) {
    }

    public record DocumentResponse(
            UUID id,
            UUID profileId,
            UUID jobId,
            DocumentType type,
            DocumentStatus status,
            String content,
            int version,
            String modelUsed,
            Instant createdAt
    ) {
        public static DocumentResponse from(GeneratedDocument document) {
            return new DocumentResponse(
                    document.getId(),
                    document.getProfileId(),
                    document.getJobId(),
                    document.getType(),
                    document.getStatus(),
                    document.getContent(),
                    document.getVersion(),
                    document.getModelUsed(),
                    document.getCreatedAt());
        }
    }
}
