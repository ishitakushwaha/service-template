package com.example.service.exception;

import com.example.service.model.response.ErrorResponse;
import com.example.service.util.RequestIdGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

/**
 * Centralized exception handling for all REST controllers.
 *
 * <p>A global handler ensures:
 * <ul>
 *   <li>Every error response follows the same JSON shape.</li>
 *   <li>Stack traces never leak to clients.</li>
 *   <li>Unexpected exceptions are logged at ERROR level with full context.</li>
 * </ul>
 *
 * <p>Add new {@code @ExceptionHandler} methods here as domain-specific exceptions
 * are introduced (e.g., {@code ResourceNotFoundException → 404}).
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Bean Validation failures from {@code @Valid} on request bodies.
     * Returns HTTP 400 with per-field error details.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> ErrorResponse.FieldError.builder()
                        .field(fe.getField())
                        .message(fe.getDefaultMessage())
                        .build())
                .toList();

        ErrorResponse body = ErrorResponse.builder()
                .requestId(RequestIdGenerator.generate())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message("Request validation failed")
                .timestamp(Instant.now())
                .fieldErrors(fieldErrors)
                .build();

        log.warn("Validation failed: fields={}", fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Catch-all handler for any unhandled exception.
     * Logs the full stack trace internally; returns a generic 500 to the client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        String requestId = RequestIdGenerator.generate();
        log.error("Unhandled exception: requestId={}", requestId, ex);

        ErrorResponse body = ErrorResponse.builder()
                .requestId(requestId)
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
                .message("An unexpected error occurred. Please contact support with requestId: " + requestId)
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.internalServerError().body(body);
    }
}
