package com.aijobhunter.common.error;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class ApiExceptionTest {

    @Test
    void factoriesSetStatusAndCode() {
        assertEquals(HttpStatus.NOT_FOUND, ApiException.notFound("x").getStatus());
        assertEquals(ErrorCode.NOT_FOUND, ApiException.notFound("x").getCode());
        assertEquals(HttpStatus.CONFLICT, ApiException.conflict("x").getStatus());
        assertEquals(HttpStatus.BAD_REQUEST, ApiException.badRequest("x").getStatus());
        assertEquals(HttpStatus.FORBIDDEN, ApiException.forbidden("x").getStatus());
        assertEquals(HttpStatus.UNAUTHORIZED, ApiException.unauthorized("x").getStatus());
        assertEquals(HttpStatus.PAYMENT_REQUIRED, ApiException.quotaExceeded("x").getStatus());
        assertEquals(ErrorCode.QUOTA_EXCEEDED, ApiException.quotaExceeded("x").getCode());
    }
}
