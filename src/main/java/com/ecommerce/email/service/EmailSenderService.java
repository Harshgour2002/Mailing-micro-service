package com.ecommerce.email.service;

import com.ecommerce.email.dto.OrderConfirmedEvent;
import com.ecommerce.email.dto.OrderDispatchedEmailRequest;

public interface EmailSenderService {
    void sendOrderConfirmation(OrderConfirmedEvent event);

    void sendOrderDispatched(OrderDispatchedEmailRequest request);
}
