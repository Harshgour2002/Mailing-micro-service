package com.ecommerce.email.controller;

import com.ecommerce.email.dto.EmailLogResponse;
import com.ecommerce.email.service.EmailLogService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/emails/logs")
@RequiredArgsConstructor
public class EmailLogController {

    private final EmailLogService emailLogService;

    @GetMapping
    @Operation(summary = "Get paginated email logs")
    public ResponseEntity<Page<EmailLogResponse>> getEmailLogs(@ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(emailLogService.getLogs(pageable));
    }
}
