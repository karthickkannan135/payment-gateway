package com.payment.gateway.dto;

import com.payment.gateway.model.PaymentMethod;
import com.payment.gateway.model.PaymentStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentRequest {

        @NotBlank(message = "Order ID is required")
        private String orderId;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        private BigDecimal amount;

        @NotBlank(message = "Currency is required")
        @Size(min = 3, max = 3, message = "Currency must be 3 characters (e.g. USD, INR)")
        private String currency;

        @NotNull(message = "Payment method is required")
        private PaymentMethod paymentMethod;

        private String cardHolderName;

        @Pattern(regexp = "^[0-9]{16}$", message = "Card number must be 16 digits")
        private String cardNumber;

        @Pattern(regexp = "^(0[1-9]|1[0-2])/[0-9]{2}$", message = "Expiry must be in MM/YY format")
        private String cardExpiry;

        @Pattern(regexp = "^[0-9]{3,4}$", message = "CVV must be 3 or 4 digits")
        private String cvv;

        private String upiId;
        private String description;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentResponse {
        private Long id;
        private String transactionId;
        private String orderId;
        private BigDecimal amount;
        private String currency;
        private PaymentStatus status;
        private PaymentMethod paymentMethod;
        private String cardHolderName;
        private String maskedCardNumber;
        private String description;
        private String message;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PaymentSummary {
        private Long id;
        private String transactionId;
        private String orderId;
        private BigDecimal amount;
        private String currency;
        private PaymentStatus status;
        private PaymentMethod paymentMethod;
        private LocalDateTime createdAt;
    }
}
