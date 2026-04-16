package com.payment.gateway.service;

import com.payment.gateway.dto.PaymentDTO;
import com.payment.gateway.dto.RefundDTO;
import com.payment.gateway.exception.PaymentException;
import com.payment.gateway.model.*;
import com.payment.gateway.repository.PaymentRepository;
import com.payment.gateway.repository.RefundRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RefundRepository refundRepository;
    private final Random random = new Random();

    @Transactional
    public PaymentDTO.PaymentResponse initiatePayment(PaymentDTO.PaymentRequest request) {
        log.info("Initiating payment for orderId: {}", request.getOrderId());

        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            throw new PaymentException("Payment already exists for orderId: " + request.getOrderId());
        }

        String transactionId = "TXN-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 16);

        Payment payment = Payment.builder()
                .transactionId(transactionId)
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .currency(request.getCurrency().toUpperCase())
                .status(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .cardHolderName(request.getCardHolderName())
                .maskedCardNumber(maskCardNumber(request.getCardNumber()))
                .description(request.getDescription())
                .build();

        payment = paymentRepository.save(payment);

        // Simulate payment processing
        payment = processPayment(payment);

        return mapToResponse(payment, "Payment " + payment.getStatus().name().toLowerCase());
    }

    private Payment processPayment(Payment payment) {
        log.info("Processing payment: {}", payment.getTransactionId());
        payment.setStatus(PaymentStatus.PROCESSING);
        payment = paymentRepository.save(payment);

        // Simulate success/failure (90% success rate)
        boolean isSuccess = random.nextInt(10) < 9;

        if (isSuccess) {
            payment.setStatus(PaymentStatus.SUCCESS);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason("Transaction declined by bank");
        }

        return paymentRepository.save(payment);
    }

    public PaymentDTO.PaymentResponse getPaymentByTransactionId(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new PaymentException("Payment not found: " + transactionId));
        return mapToResponse(payment, "Payment fetched successfully");
    }

    public PaymentDTO.PaymentResponse getPaymentByOrderId(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new PaymentException("Payment not found for orderId: " + orderId));
        return mapToResponse(payment, "Payment fetched successfully");
    }

    public List<PaymentDTO.PaymentSummary> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO.PaymentSummary> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status).stream()
                .map(this::mapToSummary)
                .collect(Collectors.toList());
    }

    @Transactional
    public RefundDTO.RefundResponse initiateRefund(RefundDTO.RefundRequest request) {
        log.info("Initiating refund for transaction: {}", request.getTransactionId());

        Payment payment = paymentRepository.findByTransactionId(request.getTransactionId())
                .orElseThrow(() -> new PaymentException("Payment not found: " + request.getTransactionId()));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new PaymentException("Refund can only be initiated for successful payments");
        }

        if (request.getRefundAmount().compareTo(payment.getAmount()) > 0) {
            throw new PaymentException("Refund amount cannot exceed payment amount");
        }

        String refundId = "REF-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 12);

        Refund refund = Refund.builder()
                .refundId(refundId)
                .payment(payment)
                .refundAmount(request.getRefundAmount())
                .status(RefundStatus.PROCESSING)
                .reason(request.getReason())
                .build();

        refund = refundRepository.save(refund);

        // Simulate refund success
        refund.setStatus(RefundStatus.SUCCESS);
        refund = refundRepository.save(refund);

        // Update original payment status
        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);

        return RefundDTO.RefundResponse.builder()
                .id(refund.getId())
                .refundId(refund.getRefundId())
                .transactionId(payment.getTransactionId())
                .refundAmount(refund.getRefundAmount())
                .status(refund.getStatus())
                .reason(refund.getReason())
                .message("Refund processed successfully")
                .createdAt(refund.getCreatedAt())
                .updatedAt(refund.getUpdatedAt())
                .build();
    }

    @Transactional
    public PaymentDTO.PaymentResponse cancelPayment(String transactionId) {
        Payment payment = paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new PaymentException("Payment not found: " + transactionId));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentException("Only PENDING payments can be cancelled");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        payment = paymentRepository.save(payment);

        return mapToResponse(payment, "Payment cancelled successfully");
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return null;
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    private PaymentDTO.PaymentResponse mapToResponse(Payment payment, String message) {
        return PaymentDTO.PaymentResponse.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .cardHolderName(payment.getCardHolderName())
                .maskedCardNumber(payment.getMaskedCardNumber())
                .description(payment.getDescription())
                .message(message)
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    private PaymentDTO.PaymentSummary mapToSummary(Payment payment) {
        return PaymentDTO.PaymentSummary.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .orderId(payment.getOrderId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .createdAt(payment.getCreatedAt())
                .build();
    }
}
