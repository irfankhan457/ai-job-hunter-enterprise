package com.aijobhunter.documentplatform.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentMetadataResponse;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DocumentResponse;
import com.aijobhunter.documentplatform.application.dto.DocumentDtos.DownloadDescriptorResponse;
import com.aijobhunter.documentplatform.application.service.DocumentApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Duration;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/documents")
@Tag(name = "Document Platform", description = "Document storage and metadata (no content parsing / AI)")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class DocumentController {

    private final DocumentApplicationService service;

    public DocumentController(DocumentApplicationService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Upload a document (PDF, DOCX, TXT)")
    @ApiResponses({
        @ApiResponse(
                responseCode = "201",
                description = "Stored",
                content = @Content(schema = @Schema(implementation = DocumentResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid or unsupported file")
    })
    public DocumentResponse upload(@RequestParam("file") MultipartFile file) {
        return service.upload(SecurityUtils.requirePrincipal(), file);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document record")
    @ApiResponse(responseCode = "404", description = "Not found")
    public DocumentResponse get(@PathVariable UUID id) {
        return service.get(SecurityUtils.requirePrincipal(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Soft-delete a document")
    public void delete(@PathVariable UUID id) {
        service.delete(SecurityUtils.requirePrincipal(), id);
    }

    @GetMapping("/{id}/metadata")
    @Operation(summary = "Get document metadata only")
    public DocumentMetadataResponse metadata(@PathVariable UUID id) {
        return service.metadata(SecurityUtils.requirePrincipal(), id);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download document bytes (optional expiring token)")
    public ResponseEntity<Resource> download(
            @PathVariable UUID id,
            @Parameter(description = "Optional download token") @RequestParam(required = false) String token) {
        return service.download(SecurityUtils.requirePrincipal(), id, token);
    }

    @PostMapping("/{id}/download-link")
    @Operation(summary = "Create expiring download URL/token")
    public DownloadDescriptorResponse downloadLink(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "15") long ttlMinutes) {
        // Cap TTL to reduce long-lived token exposure (1 minute .. 24 hours)
        long capped = Math.min(24 * 60L, Math.max(1L, ttlMinutes));
        return service.createDownloadLink(
                SecurityUtils.requirePrincipal(), id, Duration.ofMinutes(capped));
    }
}
