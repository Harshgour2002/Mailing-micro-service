package com.ecommerce.email.exception;

import com.ecommerce.email.dto.ApiErrorResponse;
import com.ecommerce.email.util.CorrelationIdHolder;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiErrorResponse> handleAppException(AppException exception) {
        log.warn("Business exception occurred: {}", exception.getMessage());
        return buildResponse(exception.getStatus(), exception.getMessage(), exception.getErrorCode(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(this::getValidationMessage)
                .toList();
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", "VALIDATION_ERROR", errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", "VALIDATION_ERROR",
                exception.getConstraintViolations().stream().map(v -> v.getPropertyPath() + " " + v.getMessage()).toList());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnhandledException(Exception exception) {
        log.error("Unexpected exception", exception);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected internal error", "INTERNAL_SERVER_ERROR", List.of(exception.getMessage()));
    }

    private ResponseEntity<ApiErrorResponse> buildResponse(HttpStatus status, String message, String errorCode,
                                                           List<String> details) {
        ApiErrorResponse response = new ApiErrorResponse(
                message,
                errorCode,
                status.value(),
                OffsetDateTime.now(),
                CorrelationIdHolder.getCorrelationId(),
                details
        );
        return ResponseEntity.status(status).body(response);
    }

    private String getValidationMessage(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
