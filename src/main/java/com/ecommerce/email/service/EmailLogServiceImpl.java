package com.ecommerce.email.service;

import com.ecommerce.email.dto.EmailLogResponse;
import com.ecommerce.email.mapper.EmailLogMapper;
import com.ecommerce.email.repository.EmailLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailLogServiceImpl implements EmailLogService {

    private final EmailLogRepository emailLogRepository;
    private final EmailLogMapper emailLogMapper;

    @Override
    public Page<EmailLogResponse> getLogs(Pageable pageable) {
        return emailLogRepository.findAll(pageable).map(emailLogMapper::toResponse);
    }
}
