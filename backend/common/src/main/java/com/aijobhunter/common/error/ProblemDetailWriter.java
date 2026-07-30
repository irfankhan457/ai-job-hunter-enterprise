package com.aijobhunter.common.error;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * Shared writer for problem-style JSON used by {@link GlobalExceptionHandler} and security filters.
 */
@Component
public class ProblemDetailWriter {

    private final ObjectMapper objectMapper;

    public ProblemDetailWriter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void write(
            HttpServletRequest request,
            HttpServletResponse response,
            int status,
            String code,
            String title,
            String detail)
            throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), body(request, status, code, title, detail, List.of()));
    }

    public ProblemDetailResponse body(
            HttpServletRequest request,
            int status,
            String code,
            String title,
            String detail,
            List<ProblemDetailResponse.FieldError> errors) {
        String correlationId = MDC.get("correlationId");
        if (correlationId == null || correlationId.isBlank()) {
            correlationId = UUID.randomUUID().toString();
        }
        String path = request == null ? null : request.getRequestURI();
        return new ProblemDetailResponse(
                "about:blank",
                title,
                status,
                detail,
                code,
                path,
                correlationId,
                Instant.now(),
                errors == null ? List.of() : errors,
                Map.of());
    }
}
