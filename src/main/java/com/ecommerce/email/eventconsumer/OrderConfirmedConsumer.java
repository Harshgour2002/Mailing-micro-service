package com.ecommerce.email.eventconsumer;

import com.ecommerce.email.dto.OrderConfirmedEvent;
import com.ecommerce.email.service.EmailSenderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderConfirmedConsumer {

    private final EmailSenderService emailSenderService;

    @KafkaListener(topics = "order-confirmed", groupId = "email-service")
    public void consume(OrderConfirmedEvent event,
                        @Header(KafkaHeaders.RECEIVED_KEY) String key,
                        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.info("Received order confirmed event from topic={} key={} orderId={}", topic, key, event.getOrderId());
        emailSenderService.sendOrderConfirmation(event);
    }
}
