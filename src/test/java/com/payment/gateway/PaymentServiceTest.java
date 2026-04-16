package com.payment.gateway;

import com.payment.gateway.dto.PaymentDTO;
import com.payment.gateway.dto.RefundDTO;
import com.payment.gateway.exception.PaymentException;
import com.payment.gateway.model.*;
import com.payment.gateway.repository.PaymentRepository;
import com.payment.gateway.repository.RefundRepository;
import com.payment.gateway.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RefundRepository refundRepository;

    private PaymentDTO.PaymentRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = PaymentDTO.PaymentRequest.builder()
                .orderId("ORDER-001")
                .amount(new BigDecimal("500.00"))
                .currency("INR")
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .cardHolderName("John Doe")
                .cardNumber("4111111111111111")
                .cardExpiry("12/26")
                .cvv("123")
                .description("Test payment")
                .build();
    }

    @Test
    void testInitiatePayment_Success() {
        PaymentDTO.PaymentResponse response = paymentService.initiatePayment(validRequest);

        assertNotNull(response);
        assertNotNull(response.getTransactionId());
        assertEquals("ORDER-001", response.getOrderId());
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals("INR", response.getCurrency());
        assertNotNull(response.getStatus());
    }

    @Test
    void testInitiatePayment_DuplicateOrderId() {
        paymentService.initiatePayment(validRequest);

        PaymentDTO.PaymentRequest duplicate = PaymentDTO.PaymentRequest.builder()
                .orderId("ORDER-001")
                .amount(new BigDecimal("200.00"))
                .currency("INR")
                .paymentMethod(PaymentMethod.UPI)
                .build();

        assertThrows(PaymentException.class, () -> paymentService.initiatePayment(duplicate));
    }

    @Test
    void testGetPaymentByTransactionId_NotFound() {
        assertThrows(PaymentException.class,
                () -> paymentService.getPaymentByTransactionId("INVALID-TXN"));
    }

    @Test
    void testGetAllPayments() {
        paymentService.initiatePayment(validRequest);

        var payments = paymentService.getAllPayments();
        assertFalse(payments.isEmpty());
    }

    @Test
    void testCancelPendingPayment() {
        // Create a PENDING payment directly in DB
        Payment pending = Payment.builder()
                .transactionId("TXN-CANCEL-TEST")
                .orderId("ORDER-CANCEL")
                .amount(new BigDecimal("100.00"))
                .currency("INR")
                .status(PaymentStatus.PENDING)
                .paymentMethod(PaymentMethod.UPI)
                .build();
        paymentRepository.save(pending);

        PaymentDTO.PaymentResponse response = paymentService.cancelPayment("TXN-CANCEL-TEST");
        assertEquals(PaymentStatus.CANCELLED, response.getStatus());
    }

    @Test
    void testRefund_SuccessfulPayment() {
        // Create a SUCCESS payment directly in DB
        Payment success = Payment.builder()
                .transactionId("TXN-REFUND-TEST")
                .orderId("ORDER-REFUND")
                .amount(new BigDecimal("300.00"))
                .currency("INR")
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .build();
        paymentRepository.save(success);

        RefundDTO.RefundRequest refundRequest = RefundDTO.RefundRequest.builder()
                .transactionId("TXN-REFUND-TEST")
                .refundAmount(new BigDecimal("300.00"))
                .reason("Customer request")
                .build();

        RefundDTO.RefundResponse refundResponse = paymentService.initiateRefund(refundRequest);

        assertNotNull(refundResponse);
        assertNotNull(refundResponse.getRefundId());
        assertEquals(RefundStatus.SUCCESS, refundResponse.getStatus());
    }

    @Test
    void testRefund_ExceedsPaymentAmount() {
        Payment success = Payment.builder()
                .transactionId("TXN-EXCEED-TEST")
                .orderId("ORDER-EXCEED")
                .amount(new BigDecimal("100.00"))
                .currency("INR")
                .status(PaymentStatus.SUCCESS)
                .paymentMethod(PaymentMethod.DEBIT_CARD)
                .build();
        paymentRepository.save(success);

        RefundDTO.RefundRequest refundRequest = RefundDTO.RefundRequest.builder()
                .transactionId("TXN-EXCEED-TEST")
                .refundAmount(new BigDecimal("999.00"))
                .reason("Overcharge")
                .build();

        assertThrows(PaymentException.class, () -> paymentService.initiateRefund(refundRequest));
    }
}
