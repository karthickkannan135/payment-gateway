package com.payment.gateway.dto;

import com.payment.gateway.model.RefundStatus;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RefundDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefundRequest {

        @NotBlank(message = "Transaction ID is required")
        private String transactionId;

        @NotNull(message = "Refund amount is required")
        @DecimalMin(value = "0.01", message = "Refund amount must be greater than 0")
        private BigDecimal refundAmount;

        private String reason;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RefundResponse {
        private Long id;
        private String refundId;
        private String transactionId;
        private BigDecimal refundAmount;
        private RefundStatus status;
        private String reason;
        private String message;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
