package com.ecommerce.email.mapper;

import com.ecommerce.email.dto.EmailLogResponse;
import com.ecommerce.email.entity.EmailLog;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface EmailLogMapper {
    EmailLogResponse toResponse(EmailLog emailLog);
}
