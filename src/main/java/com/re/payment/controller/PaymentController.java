package com.re.payment.controller;

import com.re.payment.dto.DomesticPaymentRequest;
import com.re.payment.dto.InternationalPaymentRequest;
import com.re.payment.dto.RefundRequest;
import com.re.payment.model.Transaction;
import com.re.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * POST /api/payments/domestic
     * No special security header required.
     */
    @PostMapping("/domestic")
    public ResponseEntity<Map<String, Object>> domestic(@Valid @RequestBody DomesticPaymentRequest request) {
        Transaction txn = paymentService.processDomesticPayment(request);
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Domestic payment processed successfully",
                "transaction", txn
        ));
    }

    /**
     * POST /api/payments/international
     * Requires X-OTP header — validated by OtpAspect via @RequireOtp on the service method.
     */
    @PostMapping("/international")
    public ResponseEntity<Map<String, Object>> international(
            @RequestHeader(value = "X-OTP", required = false) String otp,
            @Valid @RequestBody InternationalPaymentRequest request) {
        Transaction txn = paymentService.processInternationalPayment(request);
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "International payment processed successfully",
                "transaction", txn
        ));
    }

    /**
     * POST /api/payments/refund
     * Requires X-Role: MANAGER header — validated by ManagerApprovalAspect via @RequireManagerApproval on the service method.
     */
    @PostMapping("/refund")
    public ResponseEntity<Map<String, Object>> refund(
            @RequestHeader(value = "X-Role", required = false) String role,
            @Valid @RequestBody RefundRequest request) {
        Transaction txn = paymentService.processRefund(request);
        return ResponseEntity.ok(Map.of(
                "status", "SUCCESS",
                "message", "Refund processed successfully",
                "transaction", txn
        ));
    }
}
