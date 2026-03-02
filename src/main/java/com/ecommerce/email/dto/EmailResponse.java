package com.ecommerce.email.dto;

import lombok.Builder;

@Builder
public record EmailResponse(String message, String correlationId) {
}
