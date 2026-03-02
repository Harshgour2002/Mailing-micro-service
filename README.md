# Email Notification Microservice

Production-ready Spring Boot 3 microservice for e-commerce email notifications.

## Features
- Async order confirmation flow via Kafka (`order-confirmed` topic + DLT)
- Sync order dispatched flow via REST API
- API key validation and correlation ID support
- Gmail SMTP (App Password compatible), configurable sender (default `harshgour8909@gmail.com`)
- Redis-backed rate limiting
- PostgreSQL email logs with paginated API
- Thymeleaf HTML templates
- Global exception handling, retry, circuit breaker (Resilience4j)
- Swagger/OpenAPI docs at `/swagger-ui.html`
- Health check via Actuator (`/actuator/health`)

## Folder Structure
```
src/main/java/com/ecommerce/email
├── config
├── controller
├── dto
├── entity
├── eventconsumer
├── exception
├── mapper
├── repository
├── service
└── util
```

## Local Run
1. Start infra:
   ```bash
   docker compose up -d postgres redis kafka
   ```
2. Export env vars:
   ```bash
   export MAIL_USERNAME=harshgour8909@gmail.com
   export MAIL_PASSWORD=<gmail-app-password>
   export MAIL_SENDER=harshgour8909@gmail.com
   export EMAIL_SERVICE_API_KEY=local-dev-api-key
   ```
3. Run service:
   ```bash
   mvn spring-boot:run
   ```

## Postman Testing Guide

### 1) Headers
- `X-API-KEY: local-dev-api-key`
- `X-Correlation-Id: test-corr-001` (optional; auto-generated when absent)

### 2) Order Dispatched Email API
**POST** `http://localhost:8080/api/v1/emails/order-dispatched`

Sample body:
```json
{
  "orderId": "ORD-1001",
  "customerEmail": "customer@example.com",
  "customerName": "John Doe",
  "courierName": "Blue Dart",
  "trackingNumber": "AWB123456"
}
```
Expected response: `202 Accepted`
```json
{
  "message": "Order dispatched email sent",
  "correlationId": "test-corr-001"
}
```

### 3) Email Logs API
**GET** `http://localhost:8080/api/v1/emails/logs?page=0&size=10&sort=createdAt,desc`

Expected response: `200 OK` with Spring page payload.

### 4) Verify Kafka Confirmation Flow Locally
1. Produce message to Kafka topic `order-confirmed`:
```bash
kafka-console-producer.sh --bootstrap-server localhost:9092 --topic order-confirmed
```
2. Paste JSON:
```json
{"eventId":"evt-1001","orderId":"ORD-1001","customerEmail":"customer@example.com","customerName":"John Doe","totalAmount":1599.99}
```
3. Check app logs for consumer message and mail sent confirmation.

### 5) Verify Email Delivery
- Ensure Gmail App Password is configured.
- Check recipient mailbox and spam folder.
- Query logs API to confirm `status=SUCCESS`.

### 6) Failure Scenarios to Validate
- Invalid API key -> `401`
- Missing required fields -> `400`
- SMTP wrong password -> failed log entry + `500`
- Hit API rapidly > 5/min/order -> `429`
- Duplicate Kafka confirmation event -> skipped (idempotent)

## Testing
```bash
mvn test
```

## Docker
```bash
docker compose up --build
```
