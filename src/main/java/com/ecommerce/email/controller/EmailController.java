package com.ecommerce.email.controller;

import com.ecommerce.email.config.RateLimiter;
import com.ecommerce.email.dto.EmailResponse;
import com.ecommerce.email.dto.OrderDispatchedEmailRequest;
import com.ecommerce.email.service.EmailSenderService;
import com.ecommerce.email.util.CorrelationIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/v1/emails")
@RequiredArgsConstructor
@Validated
public class EmailController {

    private final EmailSenderService emailSenderService;
    private final RateLimiter rateLimiter;

    @PostMapping("/order-dispatched")
    @Operation(summary = "Send order dispatched email",
            description = "Triggered by seller mobile app to notify customer that order was dispatched",
            security = @SecurityRequirement(name = "apiKey"))
    @ApiResponse(responseCode = "202", description = "Email accepted for delivery")
    public ResponseEntity<EmailResponse> sendOrderDispatchedEmail(@Valid @RequestBody OrderDispatchedEmailRequest request) {
        rateLimiter.enforceRateLimit("dispatch-mail:" + request.getOrderId(), 5, Duration.ofMinutes(1));
        emailSenderService.sendOrderDispatched(request);
        return ResponseEntity.accepted().body(EmailResponse.builder()
                .message("Order dispatched email sent")
                .correlationId(CorrelationIdHolder.getCorrelationId())
                .build());
    }
}
