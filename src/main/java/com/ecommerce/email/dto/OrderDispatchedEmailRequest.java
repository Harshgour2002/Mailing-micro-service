package com.ecommerce.email.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDispatchedEmailRequest {

    @Schema(example = "ORD-10234")
    @NotBlank
    private String orderId;

    @Schema(example = "customer@example.com")
    @NotBlank
    private String customerEmail;

    @Schema(example = "John Customer")
    @NotBlank
    private String customerName;

    @Schema(example = "Blue Dart")
    @NotBlank
    private String courierName;

    @Schema(example = "AWB12345678")
    @NotBlank
    private String trackingNumber;
}
