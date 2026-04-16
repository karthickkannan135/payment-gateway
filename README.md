# Payment Gateway - Spring Boot

A complete Payment Gateway REST API built with Spring Boot 3, JPA, H2 (in-memory database), and Spring Security.

---

## Tech Stack

| Layer        | Technology              |
|--------------|-------------------------|
| Framework    | Spring Boot 3.2         |
| Language     | Java 17                 |
| Database     | H2 (in-memory)          |
| ORM          | Spring Data JPA         |
| Validation   | Jakarta Validation      |
| Security     | Spring Security         |
| Build Tool   | Maven                   |

---

## Project Structure

```
payment-gateway/
├── src/
│   ├── main/java/com/payment/gateway/
│   │   ├── PaymentGatewayApplication.java
│   │   ├── controller/
│   │   │   └── PaymentController.java
│   │   ├── service/
│   │   │   └── PaymentService.java
│   │   ├── model/
│   │   │   ├── Payment.java
│   │   │   ├── PaymentStatus.java
│   │   │   ├── PaymentMethod.java
│   │   │   ├── Refund.java
│   │   │   └── RefundStatus.java
│   │   ├── repository/
│   │   │   ├── PaymentRepository.java
│   │   │   └── RefundRepository.java
│   │   ├── dto/
│   │   │   ├── PaymentDTO.java
│   │   │   ├── RefundDTO.java
│   │   │   └── ApiResponse.java
│   │   ├── exception/
│   │   │   ├── PaymentException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   └── config/
│   │       └── SecurityConfig.java
│   └── main/resources/
│       └── application.properties
└── pom.xml
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the Application

```bash
cd payment-gateway
mvn spring-boot:run
```

Server starts at: `http://localhost:8080`

H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:paymentdb`
- Username: `sa`
- Password: *(leave blank)*

### Run Tests

```bash
mvn test
```

---

## API Reference

### Base URL
```
http://localhost:8080/api/v1
```

---

### 1. Initiate Payment

**POST** `/api/v1/payments`

**Request Body:**
```json
{
  "orderId": "ORDER-001",
  "amount": 500.00,
  "currency": "INR",
  "paymentMethod": "CREDIT_CARD",
  "cardHolderName": "John Doe",
  "cardNumber": "4111111111111111",
  "cardExpiry": "12/26",
  "cvv": "123",
  "description": "Purchase order #001"
}
```

**Payment Methods:** `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, `UPI`, `WALLET`

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Payment initiated successfully",
  "data": {
    "id": 1,
    "transactionId": "TXN-ABCD1234EFGH5678",
    "orderId": "ORDER-001",
    "amount": 500.00,
    "currency": "INR",
    "status": "SUCCESS",
    "paymentMethod": "CREDIT_CARD",
    "cardHolderName": "John Doe",
    "maskedCardNumber": "**** **** **** 1111",
    "message": "Payment success",
    "createdAt": "2025-01-01T10:00:00",
    "updatedAt": "2025-01-01T10:00:01"
  },
  "timestamp": "2025-01-01T10:00:01"
}
```

---

### 2. Get All Payments

**GET** `/api/v1/payments`

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Payments fetched successfully",
  "data": [ ... ],
  "timestamp": "..."
}
```

---

### 3. Get Payment by Transaction ID

**GET** `/api/v1/payments/transaction/{transactionId}`

---

### 4. Get Payment by Order ID

**GET** `/api/v1/payments/order/{orderId}`

---

### 5. Get Payments by Status

**GET** `/api/v1/payments/status/{status}`

**Status values:** `PENDING`, `PROCESSING`, `SUCCESS`, `FAILED`, `REFUNDED`, `CANCELLED`

---

### 6. Initiate Refund

**POST** `/api/v1/payments/refund`

**Request Body:**
```json
{
  "transactionId": "TXN-ABCD1234EFGH5678",
  "refundAmount": 500.00,
  "reason": "Customer request"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Refund initiated",
  "data": {
    "refundId": "REF-ABCD12345678",
    "transactionId": "TXN-ABCD1234EFGH5678",
    "refundAmount": 500.00,
    "status": "SUCCESS",
    "reason": "Customer request"
  }
}
```

---

### 7. Cancel Payment

**PUT** `/api/v1/payments/{transactionId}/cancel`

Only `PENDING` payments can be cancelled.

---

## Payment Status Flow

```
PENDING → PROCESSING → SUCCESS
                     → FAILED
SUCCESS → REFUNDED
PENDING → CANCELLED
```

---

## Error Response Format

```json
{
  "success": false,
  "message": "Error description here",
  "data": null,
  "timestamp": "2025-01-01T10:00:00"
}
```

---

## Notes

- Card numbers are automatically masked (only last 4 digits stored)
- Payment has ~90% simulated success rate
- Refund amount cannot exceed original payment amount
- Duplicate order IDs are rejected
