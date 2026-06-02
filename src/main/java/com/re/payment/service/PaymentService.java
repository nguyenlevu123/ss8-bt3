package com.re.payment.service;

import com.re.payment.annotation.RequireManagerApproval;
import com.re.payment.annotation.RequireOtp;
import com.re.payment.dto.DomesticPaymentRequest;
import com.re.payment.dto.InternationalPaymentRequest;
import com.re.payment.dto.RefundRequest;
import com.re.payment.model.Transaction;
import com.re.payment.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Payment Service — pure business logic.
 *
 * IMPORTANT: This service contains ZERO if-else statements related to OTP or role checks.
 * All cross-cutting security concerns are handled exclusively by AOP Aspects:
 *   - @RequireOtp      → intercepted by OtpAspect
 *   - @RequireManagerApproval → intercepted by ManagerApprovalAspect
 *
 * The service only runs when the Aspect has already validated the security headers.
 */
@Service
public class PaymentService {

    private final TransactionRepository transactionRepository;

    public PaymentService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Process a domestic payment.
     * No special security required — open to all authenticated users.
     */
    public Transaction processDomesticPayment(DomesticPaymentRequest request) {
        String code = "DOM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction transaction = new Transaction(code, request.getAmount(), request.getCurrency(), "DOMESTIC");
        return transactionRepository.save(transaction);
    }

    /**
     * Process an international payment.
     * @RequireOtp — OtpAspect will validate the X-OTP header BEFORE this method runs.
     */
    @RequireOtp
    public Transaction processInternationalPayment(InternationalPaymentRequest request) {
        String code = "INT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction transaction = new Transaction(code, request.getAmount(), request.getCurrency(), "INTERNATIONAL");
        return transactionRepository.save(transaction);
    }

    /**
     * Process a refund.
     * @RequireManagerApproval — ManagerApprovalAspect will validate the X-Role header BEFORE this method runs.
     */
    @RequireManagerApproval
    public Transaction processRefund(RefundRequest request) {
        String code = "REF-" + request.getTransactionCode();
        Transaction transaction = new Transaction(code, request.getAmount(), "VND", "REFUND");
        return transactionRepository.save(transaction);
    }
}
