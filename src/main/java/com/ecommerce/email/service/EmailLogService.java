package com.ecommerce.email.service;

import com.ecommerce.email.dto.EmailLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmailLogService {
    Page<EmailLogResponse> getLogs(Pageable pageable);
}
