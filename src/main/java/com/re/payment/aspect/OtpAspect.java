package com.re.payment.aspect;

import com.re.payment.exception.SecurityCheckException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * AOP Aspect that intercepts methods annotated with @RequireOtp.
 *
 * Pointcut strategy: @annotation(...) — NOT execution(...).
 * This ensures security is ANNOTATION-DRIVEN, not name-driven.
 * Renaming the method will NOT bypass security checks.
 *
 * Validates the X-OTP header from the incoming HTTP request.
 * If OTP is missing or does not match "123456", the transaction is rejected.
 */
@Aspect
@Component
public class OtpAspect {

    private static final String VALID_OTP = "123456";

    @Before("@annotation(com.re.payment.annotation.RequireOtp)")
    public void validateOtp() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new SecurityCheckException("Security context unavailable: cannot validate OTP.");
        }

        HttpServletRequest request = attributes.getRequest();
        String otp = request.getHeader("X-OTP");

        if (otp == null || otp.isBlank()) {
            throw new SecurityCheckException(
                "OTP validation failed: X-OTP header is missing. International payments require OTP verification."
            );
        }

        if (!VALID_OTP.equals(otp.trim())) {
            throw new SecurityCheckException(
                "OTP validation failed: Provided OTP '" + otp + "' is invalid. Transaction rejected."
            );
        }
    }
}
