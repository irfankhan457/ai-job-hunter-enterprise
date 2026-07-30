package com.aijobhunter.common.error;

import com.aijobhunter.common.ddd.DomainException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final ProblemDetailWriter problemDetailWriter;

    public GlobalExceptionHandler(ProblemDetailWriter problemDetailWriter) {
        this.problemDetailWriter = problemDetailWriter;
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ProblemDetailResponse> handleApi(ApiException ex, HttpServletRequest request) {
        if (ex.getStatus().is5xxServerError()) {
            log.error("API error [{}]: {}", ex.getCode(), ex.getMessage(), ex);
        } else {
            log.warn("API error [{}]: {}", ex.getCode(), ex.getMessage());
        }
        return build(ex.getStatus(), ex.getCode().name(), ex.getStatus().getReasonPhrase(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ProblemDetailResponse> handleDomain(DomainException ex, HttpServletRequest request) {
        log.warn("Domain rule violated: {}", ex.getMessage());
        return build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST.name(),
                "Domain rule violation",
                ex.getMessage(),
                request,
                List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetailResponse> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ProblemDetailResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        return build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED.name(),
                "Validation failed",
                "One or more fields are invalid",
                request,
                fieldErrors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetailResponse> handleConstraint(
            ConstraintViolationException ex, HttpServletRequest request) {
        List<ProblemDetailResponse.FieldError> fieldErrors = ex.getConstraintViolations().stream()
                .map(v -> new ProblemDetailResponse.FieldError(v.getPropertyPath().toString(), v.getMessage()))
                .toList();
        return build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.VALIDATION_FAILED.name(),
                "Validation failed",
                "Constraint violation",
                request,
                fieldErrors);
    }

    @ExceptionHandler({BadCredentialsException.class, AuthenticationException.class})
    public ResponseEntity<ProblemDetailResponse> handleAuth(RuntimeException ex, HttpServletRequest request) {
        return build(
                HttpStatus.UNAUTHORIZED,
                ErrorCode.UNAUTHORIZED.name(),
                "Unauthorized",
                "Authentication failed",
                request,
                List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetailResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {
        return build(
                HttpStatus.FORBIDDEN,
                ErrorCode.FORBIDDEN.name(),
                "Forbidden",
                "You do not have permission to perform this action",
                request,
                List.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetailResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String name = ex.getName() == null ? "parameter" : ex.getName();
        String detail = "Invalid value for '" + name + "': expected a valid "
                + (ex.getRequiredType() == null ? "type" : ex.getRequiredType().getSimpleName());
        log.warn("Type mismatch on {}: {}", request.getRequestURI(), detail);
        return build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST.name(),
                "Bad Request",
                detail,
                request,
                List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetailResponse> handleUnreadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {
        log.warn("Unreadable request body on {}: {}", request.getRequestURI(), ex.getMessage());
        return build(
                HttpStatus.BAD_REQUEST,
                ErrorCode.BAD_REQUEST.name(),
                "Bad Request",
                "Malformed request body",
                request,
                List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetailResponse> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Unhandled error on {}", request.getRequestURI(), ex);
        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ErrorCode.INTERNAL_ERROR.name(),
                "Internal Server Error",
                "An unexpected error occurred",
                request,
                List.of());
    }

    private ProblemDetailResponse.FieldError toFieldError(FieldError error) {
        return new ProblemDetailResponse.FieldError(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ProblemDetailResponse> build(
            HttpStatus status,
            String code,
            String title,
            String detail,
            HttpServletRequest request,
            List<ProblemDetailResponse.FieldError> errors) {
        return ResponseEntity.status(status)
                .body(problemDetailWriter.body(request, status.value(), code, title, detail, errors));
    }
}
