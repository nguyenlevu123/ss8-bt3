package com.re.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public class RefundRequest {

    /**
     * Strict alphanumeric validation to prevent SQL Injection and XSS attacks.
     * Only allows letters (a-z, A-Z) and digits (0-9), length 3-20.
     * Rejects: single quotes, spaces, equals signs, angle brackets, semicolons, etc.
     * Example attack blocked: "TXN999' OR '1'='1" → REJECTED
     */
    @NotBlank(message = "Transaction code is required")
    @Pattern(
        regexp = "^[a-zA-Z0-9]{3,20}$",
        message = "Invalid transaction code: only alphanumeric characters (3-20 chars) are allowed. Possible injection attempt detected."
    )
    private String transactionCode;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be a positive number")
    private Double amount;

    public String getTransactionCode() { return transactionCode; }
    public void setTransactionCode(String transactionCode) { this.transactionCode = transactionCode; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}
