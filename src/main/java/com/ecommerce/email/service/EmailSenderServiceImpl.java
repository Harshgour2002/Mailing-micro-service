package com.ecommerce.email.service;

import com.ecommerce.email.config.MailProperties;
import com.ecommerce.email.dto.OrderConfirmedEvent;
import com.ecommerce.email.dto.OrderDispatchedEmailRequest;
import com.ecommerce.email.entity.EmailLog;
import com.ecommerce.email.entity.EmailStatus;
import com.ecommerce.email.entity.EmailType;
import com.ecommerce.email.exception.AppException;
import com.ecommerce.email.repository.EmailLogRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.RoundingMode;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailSenderServiceImpl implements EmailSenderService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final EmailLogRepository emailLogRepository;
    private final MailProperties mailProperties;

    @Override
    @Retry(name = "emailSender")
    @CircuitBreaker(name = "emailSender", fallbackMethod = "onConfirmationFallback")
    public void sendOrderConfirmation(OrderConfirmedEvent event) {
        if (emailLogRepository.existsByOrderIdAndType(event.getOrderId(), EmailType.CONFIRMATION)) {
            log.info("Skipping duplicate confirmation email for orderId={}", event.getOrderId());
            return;
        }

        sendEmail(event.getCustomerEmail(), "Order Confirmation - " + event.getOrderId(), "order-confirmation", context -> {
            context.setVariable("customerName", event.getCustomerName());
            context.setVariable("orderId", event.getOrderId());
            context.setVariable("amount", event.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
        }, event.getOrderId(), EmailType.CONFIRMATION);
    }

    @Override
    @Retry(name = "emailSender")
    @CircuitBreaker(name = "emailSender", fallbackMethod = "onDispatchedFallback")
    public void sendOrderDispatched(OrderDispatchedEmailRequest request) {
        sendEmail(request.getCustomerEmail(), "Order Dispatched - " + request.getOrderId(), "order-dispatched", context -> {
            context.setVariable("customerName", request.getCustomerName());
            context.setVariable("orderId", request.getOrderId());
            context.setVariable("courierName", request.getCourierName());
            context.setVariable("trackingNumber", request.getTrackingNumber());
        }, request.getOrderId(), EmailType.DISPATCHED);
    }

    private void sendEmail(String recipient, String subject, String template,
                           java.util.function.Consumer<Context> contextConsumer,
                           String orderId,
                           EmailType emailType) {
        try {
            Context context = new Context();
            contextConsumer.accept(context);
            String htmlBody = templateEngine.process(template, context);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom(mailProperties.getSender());
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);

            mailSender.send(mimeMessage);
            emailLogRepository.save(buildLog(orderId, recipient, emailType, EmailStatus.SUCCESS, null));
            log.info("Email sent successfully to={} orderId={} type={}", recipient, orderId, emailType);
        } catch (MessagingException | RuntimeException exception) {
            emailLogRepository.save(buildLog(orderId, recipient, emailType, EmailStatus.FAILED, exception.getMessage()));
            throw new AppException("Failed to send email", "EMAIL_SEND_FAILURE", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private void onConfirmationFallback(OrderConfirmedEvent event, Throwable throwable) {
        log.error("Order confirmation fallback invoked for orderId={} reason={}", event.getOrderId(), throwable.getMessage());
        emailLogRepository.save(buildLog(event.getOrderId(), event.getCustomerEmail(), EmailType.CONFIRMATION,
                EmailStatus.FAILED, "Fallback: " + throwable.getMessage()));
    }

    private void onDispatchedFallback(OrderDispatchedEmailRequest request, Throwable throwable) {
        log.error("Order dispatched fallback invoked for orderId={} reason={}", request.getOrderId(), throwable.getMessage());
        emailLogRepository.save(buildLog(request.getOrderId(), request.getCustomerEmail(), EmailType.DISPATCHED,
                EmailStatus.FAILED, "Fallback: " + throwable.getMessage()));
    }

    private EmailLog buildLog(String orderId, String email, EmailType type, EmailStatus status, String errorMessage) {
        return EmailLog.builder()
                .orderId(orderId)
                .email(email)
                .type(type)
                .status(status)
                .errorMessage(errorMessage)
                .build();
    }
}
