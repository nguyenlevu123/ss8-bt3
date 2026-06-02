package com.re.payment.aspect;

import com.re.payment.exception.SecurityCheckException;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * AOP Aspect that intercepts methods annotated with @RequireManagerApproval.
 *
 * Pointcut strategy: @annotation(...) — NOT execution(...).
 * This ensures security is ANNOTATION-DRIVEN, not name-driven.
 * Renaming the method will NOT bypass security checks.
 *
 * Validates the X-Role header from the incoming HTTP request.
 * Only "MANAGER" role is permitted; any other value triggers immediate rejection.
 */
@Aspect
@Component
public class ManagerApprovalAspect {

    private static final String REQUIRED_ROLE = "MANAGER";

    @Before("@annotation(com.re.payment.annotation.RequireManagerApproval)")
    public void validateManagerRole() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            throw new SecurityCheckException("Security context unavailable: cannot validate role.");
        }

        HttpServletRequest request = attributes.getRequest();
        String role = request.getHeader("X-Role");

        if (role == null || role.isBlank()) {
            throw new SecurityCheckException(
                "Authorization failed: X-Role header is missing. Refund operations require MANAGER authorization."
            );
        }

        if (!REQUIRED_ROLE.equalsIgnoreCase(role.trim())) {
            throw new SecurityCheckException(
                "Authorization failed: Role '" + role + "' is not authorized. Only MANAGER role can process refunds."
            );
        }
    }
}
