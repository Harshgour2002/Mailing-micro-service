package com.ecommerce.email.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderConfirmedEvent {

    @NotBlank
    private String eventId;

    @NotBlank
    private String orderId;

    @Email
    @NotBlank
    private String customerEmail;

    @NotBlank
    private String customerName;

    @NotNull
    @Positive
    private BigDecimal totalAmount;
}
