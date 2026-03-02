package com.ecommerce.email.repository;

import com.ecommerce.email.entity.EmailLog;
import com.ecommerce.email.entity.EmailType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    boolean existsByOrderIdAndType(String orderId, EmailType type);
}
