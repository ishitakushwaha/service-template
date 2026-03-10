package com.example.service.model.response;

import lombok.Builder;
import lombok.Value;
import lombok.extern.jackson.Jacksonized;

import java.time.Instant;
import java.util.List;

/**
 * Uniform error envelope returned by the global exception handler.
 *
 * <p>A consistent error contract makes downstream client error-handling
 * predictable and simplifies debugging in production.
 */
@Value
@Builder
@Jacksonized
public class ErrorResponse {

    String requestId;
    int status;
    String error;
    String message;
    Instant timestamp;

    /**
     * Field-level validation errors (populated on 400 responses).
     */
    List<FieldError> fieldErrors;

    @Value
    @Builder
    @Jacksonized
    public static class FieldError {
        String field;
        String message;
    }
}
