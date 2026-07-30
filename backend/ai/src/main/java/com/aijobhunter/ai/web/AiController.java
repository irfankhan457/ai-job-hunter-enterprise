package com.aijobhunter.ai.web;

import com.aijobhunter.ai.gateway.AiGateway;
import com.aijobhunter.ai.service.DocumentGenerationService;
import com.aijobhunter.ai.web.dto.AiDtos.DocumentResponse;
import com.aijobhunter.ai.web.dto.AiDtos.GenerateDocumentRequest;
import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/ai")
@Tag(name = "AI", description = "Spring AI document generation and usage metering")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class AiController {

    private final DocumentGenerationService documentGenerationService;
    private final AiGateway aiGateway;

    public AiController(DocumentGenerationService documentGenerationService, AiGateway aiGateway) {
        this.documentGenerationService = documentGenerationService;
        this.aiGateway = aiGateway;
    }

    @PostMapping("/resume/tailor")
    @Operation(summary = "Generate a tailored resume draft via Spring AI")
    @ApiResponse(responseCode = "503", description = "AI disabled or provider unavailable")
    public DocumentResponse tailorResume(@Valid @RequestBody GenerateDocumentRequest request) {
        return documentGenerationService.tailorResume(SecurityUtils.requirePrincipal(), request);
    }

    @PostMapping("/cover-letter")
    @Operation(summary = "Generate a cover letter draft via Spring AI")
    public DocumentResponse coverLetter(@Valid @RequestBody GenerateDocumentRequest request) {
        return documentGenerationService.coverLetter(SecurityUtils.requirePrincipal(), request);
    }

    @GetMapping("/documents")
    @Operation(summary = "List generated documents for the current user")
    public List<DocumentResponse> listDocuments() {
        return documentGenerationService.listMine(SecurityUtils.requirePrincipal());
    }

    @PostMapping("/documents/{id}/accept")
    @Operation(summary = "Accept a draft document")
    public DocumentResponse accept(@PathVariable UUID id) {
        return documentGenerationService.accept(SecurityUtils.requirePrincipal(), id);
    }

    @PostMapping("/documents/{id}/discard")
    @Operation(summary = "Discard a draft document")
    public DocumentResponse discard(@PathVariable UUID id) {
        return documentGenerationService.discard(SecurityUtils.requirePrincipal(), id);
    }

    @GetMapping("/usage")
    @Operation(summary = "Token usage for the current tenant this month")
    public Map<String, Object> usage() {
        long used = aiGateway.tokensUsedThisMonth(SecurityUtils.requirePrincipal().getTenantId());
        return Map.of("tokensUsedThisMonth", used);
    }
}
