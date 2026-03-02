package com.ecommerce.email.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ApiErrorResponse(
        String message,
        String errorCode,
        int status,
        OffsetDateTime timestamp,
        String correlationId,
        List<String> details
) {
}
