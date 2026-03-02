package com.ecommerce.email.service;

import com.ecommerce.email.config.MailProperties;
import com.ecommerce.email.dto.OrderDispatchedEmailRequest;
import com.ecommerce.email.entity.EmailType;
import com.ecommerce.email.repository.EmailLogRepository;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailSenderServiceImplTest {

    @Mock
    private JavaMailSender mailSender;
    @Mock
    private TemplateEngine templateEngine;
    @Mock
    private EmailLogRepository emailLogRepository;

    @Captor
    private ArgumentCaptor<com.ecommerce.email.entity.EmailLog> logCaptor;

    private EmailSenderServiceImpl emailSenderService;

    @BeforeEach
    void setUp() {
        MailProperties mailProperties = new MailProperties();
        mailProperties.setSender("harshgour8909@gmail.com");
        emailSenderService = new EmailSenderServiceImpl(mailSender, templateEngine, emailLogRepository, mailProperties);
    }

    @Test
    void shouldSendDispatchedEmailAndCreateSuccessLog() {
        OrderDispatchedEmailRequest request = OrderDispatchedEmailRequest.builder()
                .orderId("ORD-1")
                .customerEmail("test@example.com")
                .customerName("Test")
                .courierName("DTDC")
                .trackingNumber("TRK01")
                .build();

        when(templateEngine.process(eq("order-dispatched"), any())).thenReturn("<html/>\n");
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getDefaultInstance(new Properties())));

        emailSenderService.sendOrderDispatched(request);

        verify(mailSender).send(any(MimeMessage.class));
        verify(emailLogRepository).save(logCaptor.capture());
        assertThat(logCaptor.getValue().getType()).isEqualTo(EmailType.DISPATCHED);
    }
}
