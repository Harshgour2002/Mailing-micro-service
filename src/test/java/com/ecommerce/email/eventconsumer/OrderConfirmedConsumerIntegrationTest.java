package com.ecommerce.email.eventconsumer;

import com.ecommerce.email.dto.OrderConfirmedEvent;
import com.ecommerce.email.service.EmailSenderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.mail.host=localhost"
})
@EmbeddedKafka(partitions = 1, topics = "order-confirmed")
@ActiveProfiles("test")
class OrderConfirmedConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, OrderConfirmedEvent> kafkaTemplate;

    @MockBean
    private EmailSenderService emailSenderService;

    @Test
    void shouldConsumeOrderConfirmedEventFromKafka() {
        OrderConfirmedEvent event = OrderConfirmedEvent.builder()
                .eventId("evt-1")
                .orderId("ORD-3")
                .customerEmail("kafka@example.com")
                .customerName("Kafka User")
                .totalAmount(BigDecimal.TEN)
                .build();

        kafkaTemplate.send("order-confirmed", event.getOrderId(), event);

        verify(emailSenderService, timeout(5000)).sendOrderConfirmation(any(OrderConfirmedEvent.class));
    }
}
