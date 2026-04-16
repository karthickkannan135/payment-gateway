package com.payment.gateway.controller;

import com.payment.gateway.dto.ApiResponse;
import com.payment.gateway.dto.PaymentDTO;
import com.payment.gateway.dto.RefundDTO;
import com.payment.gateway.model.PaymentStatus;
import com.payment.gateway.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /api/v1/payments
     * Initiate a new payment
     */
    @PostMapping
    public ResponseEntity<ApiResponse<PaymentDTO.PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentDTO.PaymentRequest request) {
        log.info("Received payment request for orderId: {}", request.getOrderId());
        PaymentDTO.PaymentResponse response = paymentService.initiatePayment(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment initiated successfully", response));
    }

    /**
     * GET /api/v1/payments
     * Get all payments
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<PaymentDTO.PaymentSummary>>> getAllPayments() {
        List<PaymentDTO.PaymentSummary> payments = paymentService.getAllPayments();
        return ResponseEntity.ok(ApiResponse.success("Payments fetched successfully", payments));
    }

    /**
     * GET /api/v1/payments/transaction/{transactionId}
     * Get payment by transaction ID
     */
    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<PaymentDTO.PaymentResponse>> getByTransactionId(
            @PathVariable String transactionId) {
        PaymentDTO.PaymentResponse response = paymentService.getPaymentByTransactionId(transactionId);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched", response));
    }

    /**
     * GET /api/v1/payments/order/{orderId}
     * Get payment by order ID
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResponse<PaymentDTO.PaymentResponse>> getByOrderId(
            @PathVariable String orderId) {
        PaymentDTO.PaymentResponse response = paymentService.getPaymentByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success("Payment fetched", response));
    }

    /**
     * GET /api/v1/payments/status/{status}
     * Get payments by status
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<PaymentDTO.PaymentSummary>>> getByStatus(
            @PathVariable PaymentStatus status) {
        List<PaymentDTO.PaymentSummary> payments = paymentService.getPaymentsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Payments fetched by status", payments));
    }

    /**
     * POST /api/v1/payments/refund
     * Initiate a refund
     */
    @PostMapping("/refund")
    public ResponseEntity<ApiResponse<RefundDTO.RefundResponse>> initiateRefund(
            @Valid @RequestBody RefundDTO.RefundRequest request) {
        log.info("Received refund request for transactionId: {}", request.getTransactionId());
        RefundDTO.RefundResponse response = paymentService.initiateRefund(request);
        return ResponseEntity.ok(ApiResponse.success("Refund initiated", response));
    }

    /**
     * PUT /api/v1/payments/{transactionId}/cancel
     * Cancel a payment
     */
    @PutMapping("/{transactionId}/cancel")
    public ResponseEntity<ApiResponse<PaymentDTO.PaymentResponse>> cancelPayment(
            @PathVariable String transactionId) {
        PaymentDTO.PaymentResponse response = paymentService.cancelPayment(transactionId);
        return ResponseEntity.ok(ApiResponse.success("Payment cancelled", response));
    }
}
