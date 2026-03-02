package com.ecommerce.email.controller;

import com.ecommerce.email.config.RateLimiter;
import com.ecommerce.email.config.SecurityProperties;
import com.ecommerce.email.dto.OrderDispatchedEmailRequest;
import com.ecommerce.email.service.EmailSenderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = EmailController.class)
@Import(EmailControllerTest.TestConfig.class)
class EmailControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmailSenderService emailSenderService;

    @Autowired
    private RateLimiter rateLimiter;

    @Test
    void shouldReturnAcceptedWhenRequestValid() throws Exception {
        OrderDispatchedEmailRequest request = OrderDispatchedEmailRequest.builder()
                .orderId("ORD-2")
                .customerEmail("customer@example.com")
                .customerName("Customer")
                .courierName("BlueDart")
                .trackingNumber("TRACK")
                .build();

        doNothing().when(emailSenderService).sendOrderDispatched(any());
        doNothing().when(rateLimiter).enforceRateLimit(any(), anyInt(), any(Duration.class));

        mockMvc.perform(post("/api/v1/emails/order-dispatched")
                        .header("X-API-KEY", "test-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        EmailSenderService emailSenderService() {
            return mock(EmailSenderService.class);
        }

        @Bean
        RateLimiter rateLimiter() {
            return mock(RateLimiter.class);
        }

        @Bean
        SecurityProperties securityProperties() {
            SecurityProperties p = new SecurityProperties();
            p.setHeaderName("X-API-KEY");
            p.setKey("test-key");
            return p;
        }
    }
}
