package com.ecommerce.email.dto;

import com.ecommerce.email.entity.EmailStatus;
import com.ecommerce.email.entity.EmailType;

import java.time.OffsetDateTime;

public record EmailLogResponse(
        Long id,
        String orderId,
        String email,
        EmailType type,
        EmailStatus status,
        String errorMessage,
        OffsetDateTime createdAt
) {
}
