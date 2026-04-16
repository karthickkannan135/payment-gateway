package com.payment.gateway;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.gateway.dto.PaymentDTO;
import com.payment.gateway.model.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testInitiatePayment_Returns201() throws Exception {
        PaymentDTO.PaymentRequest request = PaymentDTO.PaymentRequest.builder()
                .orderId("ORDER-CTRL-001")
                .amount(new BigDecimal("250.00"))
                .currency("INR")
                .paymentMethod(PaymentMethod.CREDIT_CARD)
                .cardHolderName("Jane Doe")
                .cardNumber("4111111111111111")
                .cardExpiry("11/27")
                .cvv("456")
                .description("Controller test payment")
                .build();

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.orderId").value("ORDER-CTRL-001"))
                .andExpect(jsonPath("$.data.transactionId").exists());
    }

    @Test
    void testInitiatePayment_ValidationFails() throws Exception {
        PaymentDTO.PaymentRequest request = PaymentDTO.PaymentRequest.builder()
                .orderId("")
                .amount(new BigDecimal("-10"))
                .currency("INVALID")
                .paymentMethod(null)
                .build();

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testGetAllPayments_Returns200() throws Exception {
        mockMvc.perform(get("/api/v1/payments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetByTransactionId_NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/payments/transaction/TXN-UNKNOWN"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testGetByStatus_Returns200() throws Exception {
        mockMvc.perform(get("/api/v1/payments/status/SUCCESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
