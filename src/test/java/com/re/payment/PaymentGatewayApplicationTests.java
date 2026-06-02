package com.re.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ===================================================================
    // DOMESTIC PAYMENT — No security required
    // ===================================================================

    @Test
    @DisplayName("TC01: Domestic payment - SUCCESS (no headers needed)")
    void domesticPayment_success() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("amount", 500000, "currency", "VND"));

        mockMvc.perform(post("/api/payments/domestic")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.transaction.type").value("DOMESTIC"));
    }

    // ===================================================================
    // INTERNATIONAL PAYMENT — @RequireOtp via OtpAspect
    // ===================================================================

    @Test
    @DisplayName("TC02: International payment - FAIL (X-OTP header missing)")
    void internationalPayment_missingOtp() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("amount", 200, "currency", "USD"));

        mockMvc.perform(post("/api/payments/international")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("X-OTP header is missing")));
    }

    @Test
    @DisplayName("TC03: International payment - FAIL (invalid OTP '000000')")
    void internationalPayment_wrongOtp() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("amount", 200, "currency", "USD"));

        mockMvc.perform(post("/api/payments/international")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-OTP", "000000")
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("invalid")));
    }

    @Test
    @DisplayName("TC04: International payment - SUCCESS (correct OTP '123456')")
    void internationalPayment_validOtp() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("amount", 200, "currency", "USD"));

        mockMvc.perform(post("/api/payments/international")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-OTP", "123456")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.transaction.type").value("INTERNATIONAL"));
    }

    // ===================================================================
    // REFUND — @RequireManagerApproval via ManagerApprovalAspect
    // ===================================================================

    @Test
    @DisplayName("TC05: Refund - FAIL (X-Role header missing)")
    void refund_missingRole() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("transactionCode", "TXN999", "amount", 100));

        mockMvc.perform(post("/api/payments/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("X-Role header is missing")));
    }

    @Test
    @DisplayName("TC06: Refund - FAIL (role is 'USER', not 'MANAGER')")
    void refund_insufficientRole() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("transactionCode", "TXN999", "amount", 100));

        mockMvc.perform(post("/api/payments/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Role", "USER")
                        .content(body))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("not authorized")));
    }

    @Test
    @DisplayName("TC07: Refund - SUCCESS (role is 'MANAGER', valid code)")
    void refund_validManager() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("transactionCode", "TXN999", "amount", 100));

        mockMvc.perform(post("/api/payments/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Role", "MANAGER")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.transaction.type").value("REFUND"));
    }

    @Test
    @DisplayName("TC08: Refund - FAIL (SQL Injection attempt in transactionCode)")
    void refund_sqlInjectionBlocked() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("transactionCode", "TXN999' OR '1'='1", "amount", 100));

        mockMvc.perform(post("/api/payments/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Role", "MANAGER")
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details.transactionCode").value(
                        org.hamcrest.Matchers.containsString("only alphanumeric characters")));
    }

    @Test
    @DisplayName("TC09: Refund - FAIL (XSS attack attempt in transactionCode)")
    void refund_xssBlocked() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("transactionCode", "<script>alert(1)</script>", "amount", 100));

        mockMvc.perform(post("/api/payments/refund")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Role", "MANAGER")
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.details.transactionCode").value(
                        org.hamcrest.Matchers.containsString("only alphanumeric characters")));
    }
}
