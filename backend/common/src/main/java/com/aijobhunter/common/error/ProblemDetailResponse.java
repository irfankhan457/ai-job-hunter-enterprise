package com.aijobhunter.common.error;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ProblemDetailResponse(
        String type,
        String title,
        int status,
        String detail,
        String code,
        String path,
        String correlationId,
        Instant timestamp,
        List<FieldError> errors,
        Map<String, Object> extensions
) {
    public record FieldError(String field, String message) {
    }
}
