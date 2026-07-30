package com.aijobhunter.resumeparser.infrastructure.web;

import com.aijobhunter.common.security.Roles;
import com.aijobhunter.common.security.SecurityUtils;
import com.aijobhunter.common.web.ApiPaths;
import com.aijobhunter.resumeparser.application.dto.ResumeParserDtos.ParseResponse;
import com.aijobhunter.resumeparser.application.service.ResumeParserApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_V1 + "/resume-parser")
@Tag(name = "Resume Parser", description = "Deterministic resume parsing from Document Platform (no AI/LLM)")
@PreAuthorize(Roles.HAS_ORG_MEMBER)
public class ResumeParserController {

    private final ResumeParserApplicationService service;

    public ResumeParserController(ResumeParserApplicationService service) {
        this.service = service;
    }

    @PostMapping("/parse/{documentId}")
    @Operation(summary = "Parse a document by Document Platform id")
    @ApiResponse(
            responseCode = "200",
            description = "Parse completed",
            content = @Content(schema = @Schema(implementation = ParseResponse.class)))
    public ParseResponse parse(
            @PathVariable UUID documentId,
            @Parameter(description = "Sync result into Profile Intelligence")
                    @RequestParam(defaultValue = "true")
                    boolean syncProfile) {
        return service.parseDocument(SecurityUtils.requirePrincipal(), documentId, syncProfile);
    }

    @GetMapping("/{parseId}")
    @Operation(summary = "Get a prior parse result")
    public ParseResponse get(@PathVariable UUID parseId) {
        return service.get(SecurityUtils.requirePrincipal(), parseId);
    }
}
